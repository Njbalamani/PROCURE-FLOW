package com.procureflow.notifications.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.common.exception.ResourceNotFoundException; import com.procureflow.notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.access.AccessDeniedException; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.core.userdetails.UserDetails; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {
  private final NotificationRepository repo;
  @GetMapping public ApiResponse<?> mine(@AuthenticationPrincipal UserDetails ud){ return ApiResponse.ok(repo.findByRecipientEmailOrderByIdDesc(ud.getUsername())); }
  @PatchMapping("/{id}/read") public ApiResponse<?> read(@PathVariable Long id,@AuthenticationPrincipal UserDetails ud){ var n=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Notification not found")); if(!n.getRecipientEmail().equalsIgnoreCase(ud.getUsername())) throw new AccessDeniedException("Not your notification"); n.setReadFlag(true); repo.save(n); return ApiResponse.ok(n); }
}
