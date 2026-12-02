package com.procureflow.requisitions.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*; import java.math.BigDecimal;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="requisition_items")
public class RequisitionItem extends BaseEntity {
  @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="requisition_id") private PurchaseRequisition requisition;
  @Column(nullable=false) private String itemName;
  private String specification;
  @Column(nullable=false) private Integer quantity;
  @Column(nullable=false) private BigDecimal estimatedUnitCost;
  @Column(nullable=false) private BigDecimal estimatedTotalCost;
}
