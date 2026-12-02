package com.procureflow.contracts.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.LocalDate;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="vendor_contracts")
public class VendorContract extends BaseEntity {
  @Column(nullable=false, unique=true) private String contractNumber;
  @Column(nullable=false) private Long vendorId;
  @Column(nullable=false) private String title;
  @Column(length=2000) private String terms;
  @Column(nullable=false) private LocalDate startDate;
  @Column(nullable=false) private LocalDate endDate;
  @Column(nullable=false) private BigDecimal contractValue;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private ContractStatus status;
  private String documentPath;
}
