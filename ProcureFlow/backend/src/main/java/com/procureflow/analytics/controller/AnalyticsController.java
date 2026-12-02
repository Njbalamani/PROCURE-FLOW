package com.procureflow.analytics.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.invoices.repository.InvoiceRepository; import com.procureflow.purchaseorders.entity.POStatus; import com.procureflow.purchaseorders.repository.PurchaseOrderRepository;
import com.procureflow.requisitions.repository.PurchaseRequisitionRepository; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/analytics") @RequiredArgsConstructor
public class AnalyticsController {
  private final PurchaseRequisitionRepository reqRepo; private final PurchaseOrderRepository poRepo; private final InvoiceRepository invRepo; private final VendorRepository vendorRepo;
  @GetMapping("/summary") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','FINANCE_OFFICER')") public ApiResponse<Map<String,Object>> summary(){
    Map<String,Object> m=new LinkedHashMap<>();
    m.put("requisitions", reqRepo.count()); m.put("purchaseOrders", poRepo.count()); m.put("invoices", invRepo.count()); m.put("vendors", vendorRepo.count());
    BigDecimal spend=poRepo.sumTotalAmountByStatusIn(EnumSet.of(POStatus.ISSUED,POStatus.ACKNOWLEDGED,POStatus.IN_DELIVERY,POStatus.DELIVERED));
    m.put("totalSpend", spend==null?BigDecimal.ZERO:spend); return ApiResponse.ok(m);
  }
}
