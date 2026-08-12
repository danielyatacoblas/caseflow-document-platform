package com.portfolio.caseflow.persistence;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="index_queue") public class IndexQueueJpaEntity {
 @Id public UUID id; @Column(name="case_id",nullable=false) public UUID caseId; @Column(nullable=false,length=20) public String status;
 @Column(name="attempt_count",nullable=false) public int attemptCount; @Column(name="created_at",nullable=false) public Instant createdAt; @Column(name="processed_at") public Instant processedAt; public IndexQueueJpaEntity(){}
}
