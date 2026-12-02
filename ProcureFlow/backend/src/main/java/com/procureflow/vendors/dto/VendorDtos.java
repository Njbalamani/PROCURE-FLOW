package com.procureflow.vendors.dto;
import jakarta.validation.constraints.*;
public class VendorDtos {
  public record VendorReq(@NotBlank String companyName,@NotBlank String contactPerson,@Email @NotBlank String email,String phone,String address,String taxId,String bankDetails,String category,@Min(0) @Max(5) Double rating) {}
  public record VendorRes(Long id,String companyName,String contactPerson,String email,String phone,String address,String taxId,String bankDetails,String category,Double rating,String status) {}
  public record StatusReq(@NotBlank String status) {}
}
