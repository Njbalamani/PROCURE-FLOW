package com.procureflow.users.dto;
import jakarta.validation.constraints.NotBlank;
public class DepartmentDtos {
  public record DepartmentResponse(Long id,String name,String description) {}
  public record CreateDepartmentRequest(@NotBlank String name,String description) {}
}
