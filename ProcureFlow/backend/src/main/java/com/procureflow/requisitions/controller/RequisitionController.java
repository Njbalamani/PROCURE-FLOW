package com.procureflow.requisitions.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.requisitions.dto.RequisitionDtos.*; import com.procureflow.requisitions.service.RequisitionService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/requisitions") @RequiredArgsConstructor
public class RequisitionController {
  private final RequisitionService service;
  @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','EMPLOYEE','DEPARTMENT_MANAGER')") public ApiResponse<RequisitionRes> create(@Valid @RequestBody CreateReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Created", service.create(req,ud.getUsername())); }
  @GetMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER','EMPLOYEE')") public ApiResponse<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.list(PageRequest.of(page,size,Sort.by("id").descending()),ud.getUsername())); }
  @GetMapping("/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER','EMPLOYEE')") public ApiResponse<RequisitionRes> get(@PathVariable Long id,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.get(id,ud.getUsername())); }
}
