package com.procureflow.quotations.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.LocalDate;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="vendor_quotations")
public class VendorQuotation extends BaseEntity {
  @Column(nullable=false) private Long requisitionId;
  @Column(nullable=false) private Long vendorId;
  @Column(nullable=false) private BigDecimal quotedAmount;
  @Column(nullable=false) private Integer deliveryDays;
  @Column(length=1000) private String terms;
  private LocalDate validUntil;
  @Column(nullable=false) private boolean selected;
}
