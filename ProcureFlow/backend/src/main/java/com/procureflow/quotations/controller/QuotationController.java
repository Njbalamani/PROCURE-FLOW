package com.procureflow.quotations.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.quotations.dto.QuotationDtos.*; import com.procureflow.quotations.service.QuotationService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/quotations") @RequiredArgsConstructor
public class QuotationController {
  private final QuotationService service;
  @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','VENDOR')") public ApiResponse<Res> create(@Valid @RequestBody CreateReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Created", service.create(req,ud.getUsername())); }
  @GetMapping("/requisition/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER')") public ApiResponse<?> byReq(@PathVariable Long id){ return ApiResponse.ok(service.byRequisition(id)); }
  @PostMapping("/{id}/select") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<Res> select(@PathVariable Long id,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.select(id,ud.getUsername())); }
}
