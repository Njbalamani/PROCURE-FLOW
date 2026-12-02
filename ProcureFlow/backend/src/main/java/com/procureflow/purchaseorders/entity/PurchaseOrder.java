package com.procureflow.purchaseorders.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="purchase_orders")
public class PurchaseOrder extends BaseEntity {
  @Column(nullable=false, unique=true) private String poNumber;
  @Column(nullable=false) private Long requisitionId;
  @Column(nullable=false) private Long vendorId;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private POStatus status;
  private LocalDate expectedDeliveryDate;
  @Column(nullable=false) private BigDecimal subtotal;
  @Column(nullable=false) private BigDecimal taxAmount;
  @Column(nullable=false) private BigDecimal totalAmount;
  @OneToMany(mappedBy="purchaseOrder", cascade=CascadeType.ALL, orphanRemoval=true) @Builder.Default private List<PurchaseOrderItem> items=new ArrayList<>();
}
