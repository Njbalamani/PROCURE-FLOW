package com.procureflow.purchaseorders.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="purchase_order_items")
public class PurchaseOrderItem extends BaseEntity {
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="po_id") private PurchaseOrder purchaseOrder;
  @Column(nullable=false) private String itemName;
  @Column(nullable=false) private Integer quantity;
  @Column(nullable=false) private BigDecimal unitPrice;
  @Column(nullable=false) private BigDecimal lineTotal;
}
