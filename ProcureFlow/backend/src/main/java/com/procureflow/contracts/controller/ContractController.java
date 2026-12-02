package com.procureflow.contracts.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.contracts.dto.ContractDtos.*; import com.procureflow.contracts.service.ContractService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/contracts") @RequiredArgsConstructor
public class ContractController {
  private final ContractService service;
  @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<Res> create(@Valid @RequestBody CreateReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok("Created", service.create(req,ud.getUsername())); }
  @GetMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER')") public ApiResponse<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){ return ApiResponse.ok(service.list(PageRequest.of(page,size,Sort.by("id").descending()))); }
  @GetMapping("/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER')") public ApiResponse<Res> get(@PathVariable Long id){ return ApiResponse.ok(service.get(id)); }
  @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<Res> status(@PathVariable Long id,@Valid @RequestBody StatusReq req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.updateStatus(id,req.status(),ud.getUsername())); }
}
