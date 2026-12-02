package com.procureflow.vendors.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="vendors")
public class Vendor extends BaseEntity {
  @Column(nullable=false) private String companyName;
  @Column(nullable=false) private String contactPerson;
  @Column(nullable=false, unique=true) private String email;
  private String phone; private String address; private String taxId; private String bankDetails; private String category;
  private Double rating;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private VendorStatus status;
}
