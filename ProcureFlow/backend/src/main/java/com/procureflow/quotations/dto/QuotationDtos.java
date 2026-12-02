package com.procureflow.quotations.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public class QuotationDtos {
  public record CreateReq(@NotNull Long requisitionId,@NotNull Long vendorId,@NotNull @DecimalMin("0.0") BigDecimal quotedAmount,@NotNull @Min(1) Integer deliveryDays,String terms,LocalDate validUntil){}
  public record Res(Long id,Long requisitionId,Long vendorId,BigDecimal quotedAmount,Integer deliveryDays,String terms,LocalDate validUntil,boolean selected){}
}
