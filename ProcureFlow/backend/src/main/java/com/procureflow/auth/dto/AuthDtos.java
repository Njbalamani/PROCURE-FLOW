package com.procureflow.auth.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
  public record LoginRequest(@Email @NotBlank String email,@NotBlank String password) {}
  public record RegisterRequest(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank String password,@NotBlank String role) {}
  public record AuthResponse(String token,String email,String fullName,String role) {}
}
