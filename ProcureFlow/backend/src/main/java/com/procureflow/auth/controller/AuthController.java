package com.procureflow.auth.controller;
import com.procureflow.auth.dto.AuthDtos.*; import com.procureflow.auth.service.AuthService; import com.procureflow.common.dto.ApiResponse;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
  private final AuthService service;
  @PostMapping("/register") public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req){ return ApiResponse.ok("Registered", service.register(req)); }
  @PostMapping("/login") public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req){ return ApiResponse.ok("Logged in", service.login(req)); }
}
