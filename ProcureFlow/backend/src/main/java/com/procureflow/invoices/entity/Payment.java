package com.procureflow.invoices.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.LocalDate;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="payments")
public class Payment extends BaseEntity {
  @Column(nullable=false) private Long invoiceId;
  @Column(nullable=false) private BigDecimal amount;
  @Column(nullable=false) private LocalDate paymentDate;
  @Column(nullable=false) private String method;
  @Column(nullable=false) private String referenceNo;
  @Column(nullable=false) private String status;
}
