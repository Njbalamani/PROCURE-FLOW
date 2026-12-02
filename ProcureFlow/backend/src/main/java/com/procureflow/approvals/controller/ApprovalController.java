package com.procureflow.approvals.controller;
import com.procureflow.approvals.dto.ApprovalDtos.*; import com.procureflow.approvals.service.ApprovalService; import com.procureflow.common.dto.ApiResponse;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/approvals") @RequiredArgsConstructor
public class ApprovalController {
  private final ApprovalService service;
  @GetMapping("/requisition/{id}") @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','DEPARTMENT_MANAGER','FINANCE_OFFICER','EMPLOYEE')") public ApiResponse<?> byReq(@PathVariable Long id,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.listForRequisition(id,ud.getUsername())); }
  @PostMapping("/{id}/decision") @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_MANAGER','PROCUREMENT_MANAGER')") public ApiResponse<ApprovalResponse> decide(@PathVariable Long id,@Valid @RequestBody DecisionRequest req,@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(service.decide(id,req.decision(),req.comment(),ud.getUsername())); }
}
