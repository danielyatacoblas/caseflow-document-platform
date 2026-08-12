package com.portfolio.caseflow.persistence;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="cases") public class CaseJpaEntity {
 @Id public UUID id; @Column(nullable=false,length=200) public String title; @Column(nullable=false,length=4000) public String description;
 @Column(nullable=false,length=30) public String status; @Version public long version; @Column(name="created_at",nullable=false) public Instant createdAt; @Column(name="updated_at",nullable=false) public Instant updatedAt; public CaseJpaEntity(){}
}
