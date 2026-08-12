package com.portfolio.caseflow.application;
import com.portfolio.caseflow.persistence.*;import com.portfolio.caseflow.search.CaseSearchIndex;import com.portfolio.caseflow.storage.DocumentStorage;import java.io.InputStream;import java.time.Instant;import java.util.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class CaseFlowService {
 private final CaseRepository cases;private final DocumentRepository docs;private final IndexQueueRepository queue;private final DocumentStorage storage;private final CaseSearchIndex search;
 public CaseFlowService(CaseRepository c,DocumentRepository d,IndexQueueRepository q,DocumentStorage s,CaseSearchIndex i){cases=c;docs=d;queue=q;storage=s;search=i;}
 @Transactional public CaseView create(String title,String description){Instant now=Instant.now();CaseJpaEntity e=new CaseJpaEntity();e.id=UUID.randomUUID();e.title=text(title);e.description=text(description);e.status="OPEN";e.createdAt=now;e.updatedAt=now;cases.save(e);enqueue(e.id,now);return view(e);}
 @Transactional public CaseView transition(UUID id,long expectedVersion,String status){CaseJpaEntity e=cases.findById(id).orElseThrow();if(e.version!=expectedVersion)throw new IllegalStateException("version conflict");boolean ok=(e.status.equals("OPEN")&&status.equals("IN_REVIEW"))||(e.status.equals("IN_REVIEW")&&status.equals("CLOSED"));if(!ok)throw new IllegalArgumentException("invalid transition");e.status=status;e.updatedAt=Instant.now();cases.saveAndFlush(e);enqueue(id,e.updatedAt);return view(e);}
 public Optional<CaseView> find(UUID id){return cases.findById(id).map(CaseFlowService::view);}
 @Transactional public DocumentView upload(UUID caseId,String filename,String type,long size,InputStream in){if(!cases.existsById(caseId))throw new IllegalArgumentException("case not found");UUID id=UUID.randomUUID();String key=caseId+"/"+id+"/"+filename;storage.put(key,type,size,in);DocumentJpaEntity d=new DocumentJpaEntity();d.id=id;d.caseId=caseId;d.filename=filename;d.contentType=type;d.objectKey=key;d.size=size;d.createdAt=Instant.now();docs.save(d);enqueue(caseId,d.createdAt);return doc(d);}
 public DocumentDownload download(UUID id){DocumentJpaEntity d=docs.findById(id).orElseThrow();return new DocumentDownload(d.filename,d.contentType,d.size,storage.get(d.objectKey));}
 public List<CaseSearchIndex.SearchHit> search(String q,int limit){return search.search(q,limit);}
 void enqueue(UUID caseId,Instant now){IndexQueueJpaEntity q=new IndexQueueJpaEntity();q.id=UUID.randomUUID();q.caseId=caseId;q.status="PENDING";q.createdAt=now;queue.save(q);}
 static CaseView view(CaseJpaEntity e){return new CaseView(e.id,e.title,e.description,e.status,e.version,e.updatedAt);}
 static DocumentView doc(DocumentJpaEntity d){return new DocumentView(d.id,d.caseId,d.filename,d.contentType,d.size);}
 static String text(String s){if(s==null||s.isBlank())throw new IllegalArgumentException("text required");return s.trim();}
 public record CaseView(UUID id,String title,String description,String status,long version,Instant updatedAt){}public record DocumentView(UUID id,UUID caseId,String filename,String contentType,long size){}public record DocumentDownload(String filename,String contentType,long size,InputStream stream){}
}
