package com.procureflow.audit.controller;
import com.procureflow.audit.repository.AuditLogRepository; import com.procureflow.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/audit") @RequiredArgsConstructor
public class AuditController {
  private final AuditLogRepository repo;
  @GetMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER')") public ApiResponse<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){ return ApiResponse.ok(repo.findAll(PageRequest.of(page,size,Sort.by("id").descending()))); }
}
