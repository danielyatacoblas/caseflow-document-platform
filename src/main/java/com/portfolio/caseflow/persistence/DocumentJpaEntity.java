package com.portfolio.caseflow.persistence;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="documents") public class DocumentJpaEntity {
 @Id public UUID id; @Column(name="case_id",nullable=false) public UUID caseId; @Column(nullable=false,length=240) public String filename;
 @Column(name="content_type",nullable=false,length=120) public String contentType; @Column(name="object_key",nullable=false,unique=true,length=300) public String objectKey;
 @Column(nullable=false) public long size; @Column(name="created_at",nullable=false) public Instant createdAt; public DocumentJpaEntity(){}
}
