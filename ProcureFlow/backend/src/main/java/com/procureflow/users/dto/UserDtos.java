package com.procureflow.users.dto;
import jakarta.validation.constraints.*;
public class UserDtos {
  public record UserResponse(Long id,String fullName,String email,String role,Long departmentId,boolean active) {}
  public record CreateUserRequest(@NotBlank String fullName,@Email @NotBlank String email,@NotBlank String password,@NotBlank String role,Long departmentId) {}
}
