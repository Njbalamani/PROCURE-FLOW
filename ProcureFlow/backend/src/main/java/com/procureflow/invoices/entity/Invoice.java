package com.procureflow.invoices.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.LocalDate;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="invoices")
public class Invoice extends BaseEntity {
  @Column(nullable=false, unique=true) private String invoiceNumber;
  @Column(nullable=false) private Long purchaseOrderId;
  @Column(nullable=false) private Long vendorId;
  @Column(nullable=false) private BigDecimal amount;
  @Column(nullable=false) private LocalDate invoiceDate;
  private LocalDate dueDate;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private InvoiceStatus status;
  private String documentPath;
}
