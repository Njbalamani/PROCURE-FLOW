package com.procureflow.vendors.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.vendors.dto.VendorDtos.*; import com.procureflow.vendors.service.VendorService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/vendors") @RequiredArgsConstructor
public class VendorController {
  private final VendorService service;
  @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<VendorRes> create(@Valid @RequestBody VendorReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Created", service.create(req,ud.getUsername())); }
  @GetMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','FINANCE_OFFICER','DEPARTMENT_MANAGER','EMPLOYEE')") public ApiResponse<?> list(@RequestParam(required=false) String q,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){ return ApiResponse.ok(service.list(q, PageRequest.of(page,size,Sort.by("id").descending()))); }
  @GetMapping("/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','FINANCE_OFFICER','DEPARTMENT_MANAGER','EMPLOYEE')") public ApiResponse<VendorRes> get(@PathVariable Long id){ return ApiResponse.ok(service.get(id)); }
  @PutMapping("/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<VendorRes> update(@PathVariable Long id,@Valid @RequestBody VendorReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.update(id,req,ud.getUsername())); }
  @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<VendorRes> status(@PathVariable Long id,@Valid @RequestBody StatusReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.updateStatus(id,req.status(),ud.getUsername())); }
}
