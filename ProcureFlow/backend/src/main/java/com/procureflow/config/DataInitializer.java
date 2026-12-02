package com.procureflow.config;
import com.procureflow.users.entity.*; import com.procureflow.users.repository.*;
import com.procureflow.vendors.entity.*; import com.procureflow.vendors.repository.VendorRepository;
import com.procureflow.requisitions.entity.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository;
import com.procureflow.approvals.service.ApprovalService;
import lombok.RequiredArgsConstructor; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal; import java.util.List;
@Configuration @RequiredArgsConstructor
public class DataInitializer {
  private final UserRepository users; private final DepartmentRepository depts; private final VendorRepository vendors; private final PurchaseRequisitionRepository reqs; private final ApprovalService approvalService; private final PasswordEncoder encoder;
  @Bean CommandLineRunner seedData(){
    return args -> {
      if(users.count()>0) return;
      Department it=depts.save(Department.builder().name("IT").description("Information Technology").build());
      Department fin=depts.save(Department.builder().name("Finance").description("Finance").build());
      Department ops=depts.save(Department.builder().name("Operations").description("Operations").build());
      users.saveAll(List.of(
        User.builder().fullName("Super Admin").email("admin@procureflow.local").password(encoder.encode("Admin@123")).role(Role.SUPER_ADMIN).department(it).active(true).build(),
        User.builder().fullName("Procurement Manager").email("procurement@procureflow.local").password(encoder.encode("Procure@123")).role(Role.PROCUREMENT_MANAGER).department(ops).active(true).build(),
        User.builder().fullName("Department Manager").email("manager@procureflow.local").password(encoder.encode("Manager@123")).role(Role.DEPARTMENT_MANAGER).department(it).active(true).build(),
        User.builder().fullName("Finance Officer").email("finance@procureflow.local").password(encoder.encode("Finance@123")).role(Role.FINANCE_OFFICER).department(fin).active(true).build(),
        User.builder().fullName("Employee One").email("employee@procureflow.local").password(encoder.encode("Employee@123")).role(Role.EMPLOYEE).department(it).active(true).build(),
        User.builder().fullName("Vendor User").email("vendor@procureflow.local").password(encoder.encode("Vendor@123")).role(Role.VENDOR).department(ops).active(true).build()
      ));
      vendors.save(Vendor.builder().companyName("Acme Supplies").contactPerson("Alice Acme").email("sales@acme.test").phone("555-0101").address("1 Acme Way").taxId("TAX-ACME").bankDetails("ACME-BANK-001").category("Office").rating(4.5).status(VendorStatus.ACTIVE).build());
      vendors.save(Vendor.builder().companyName("Globex IT").contactPerson("Gary Globex").email("sales@globex.test").phone("555-0202").address("2 Globex Ave").taxId("TAX-GLOBEX").bankDetails("GLOBEX-BANK-002").category("IT").rating(4.2).status(VendorStatus.ACTIVE).build());
      PurchaseRequisition pr=PurchaseRequisition.builder().requisitionNumber("REQ-SEED001").title("Laptop procurement").description("Laptops for engineering").department("IT").requestedBy("employee@procureflow.local").status(RequisitionStatus.UNDER_APPROVAL).totalEstimatedCost(new BigDecimal("3000.00")).build();
      pr.getItems().add(RequisitionItem.builder().requisition(pr).itemName("Laptop").specification("16GB/512GB").quantity(2).estimatedUnitCost(new BigDecimal("1500.00")).estimatedTotalCost(new BigDecimal("3000.00")).build());
      reqs.save(pr); approvalService.createApprovalChain(pr);
    };
  }
}
