package com.portfolio.caseflow.storage;
import io.minio.*;import java.io.InputStream;import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Component;
@Component public class MinioDocumentStorage implements DocumentStorage {
 private final MinioClient client;private final String bucket;
 public MinioDocumentStorage(@Value("${caseflow.minio.endpoint}")String endpoint,@Value("${caseflow.minio.access-key}")String access,@Value("${caseflow.minio.secret-key}")String secret,@Value("${caseflow.minio.bucket:case-documents}")String bucket){this.client=MinioClient.builder().endpoint(endpoint).credentials(access,secret).build();this.bucket=bucket;ensureBucket();}
 private void ensureBucket(){try{if(!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build()))client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());}catch(Exception e){throw new IllegalStateException("could not initialize object storage",e);}}
 public void put(String key,String type,long size,InputStream data){try{client.putObject(PutObjectArgs.builder().bucket(bucket).object(key).contentType(type).stream(data,size,-1L).build());}catch(Exception e){throw new IllegalStateException("could not store document",e);}}
 public InputStream get(String key){try{return client.getObject(GetObjectArgs.builder().bucket(bucket).object(key).build());}catch(Exception e){throw new IllegalStateException("could not read document",e);}}
}
