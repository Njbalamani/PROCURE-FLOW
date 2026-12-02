package com.procureflow.contracts.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public class ContractDtos {
  public record CreateReq(@NotNull Long vendorId,@NotBlank String title,String terms,@NotNull LocalDate startDate,@NotNull LocalDate endDate,@NotNull @DecimalMin("0.0") BigDecimal contractValue){}
  public record Res(Long id,String contractNumber,Long vendorId,String title,String terms,LocalDate startDate,LocalDate endDate,BigDecimal contractValue,String status,String documentPath){}
  public record StatusReq(@NotBlank String status){}
}
