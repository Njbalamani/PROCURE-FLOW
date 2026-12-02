package com.procureflow.invoices.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.invoices.dto.InvoiceDtos.*; import com.procureflow.invoices.service.InvoiceService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/invoices") @RequiredArgsConstructor
public class InvoiceController {
  private final InvoiceService service;
  @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_OFFICER','VENDOR')") public ApiResponse<Res> create(@Valid @RequestBody CreateReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Created", service.create(req,ud.getUsername())); }
  @GetMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER')") public ApiResponse<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){ return ApiResponse.ok(service.list(PageRequest.of(page,size,Sort.by("id").descending()))); }
  @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_OFFICER')") public ApiResponse<Res> status(@PathVariable Long id,@Valid @RequestBody StatusReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.status(id,req.status(),ud.getUsername())); }
  @PostMapping("/{id}/payments") @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_OFFICER')") public ApiResponse<PaymentRes> pay(@PathVariable Long id,@Valid @RequestBody PaymentReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Paid", service.pay(id,req,ud.getUsername())); }
  @GetMapping("/{id}/payments") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER')") public ApiResponse<?> payments(@PathVariable Long id){ return ApiResponse.ok(service.payments(id)); }
}
