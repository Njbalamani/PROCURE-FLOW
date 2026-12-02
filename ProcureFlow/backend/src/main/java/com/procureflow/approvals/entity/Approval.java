package com.procureflow.approvals.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.Instant;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="approvals")
public class Approval extends BaseEntity {
  @Column(nullable=false) private Long requisitionId;
  @Column(nullable=false) private String approverEmail;
  @Column(nullable=false) private String approverRole;
  @Column(nullable=false) private Integer level;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private ApprovalStatus status;
  private String comment; private Instant decidedAt; private BigDecimal approvalLimit;
}
