package com.procureflow.requisitions.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
import java.math.BigDecimal; import java.util.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="purchase_requisitions")
public class PurchaseRequisition extends BaseEntity {
  @Column(nullable=false, unique=true) private String requisitionNumber;
  @Column(nullable=false) private String title;
  @Column(length=2000) private String description;
  @Column(nullable=false) private String department;
  @Column(nullable=false) private String requestedBy;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private RequisitionStatus status;
  @Column(nullable=false) private BigDecimal totalEstimatedCost;
  @OneToMany(mappedBy="requisition", cascade=CascadeType.ALL, orphanRemoval=true) @Builder.Default private List<RequisitionItem> items=new ArrayList<>();
}
