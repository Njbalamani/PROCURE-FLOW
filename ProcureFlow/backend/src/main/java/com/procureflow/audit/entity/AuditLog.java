package com.procureflow.audit.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="audit_logs")
public class AuditLog extends BaseEntity {
  @Column(nullable=false) private String actorEmail;
  @Column(nullable=false) private String action;
  @Column(nullable=false) private String entityType;
  private Long entityId;
  @Column(length=2000) private String details;
}
