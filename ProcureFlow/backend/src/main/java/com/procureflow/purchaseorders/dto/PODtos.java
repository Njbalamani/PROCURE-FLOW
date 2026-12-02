package com.procureflow.purchaseorders.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate; import java.util.List;
public class PODtos {
  public record ItemReq(@NotBlank String itemName,@NotNull @Min(1) Integer quantity,@NotNull @DecimalMin("0.0") BigDecimal unitPrice){}
  public record CreateReq(@NotNull Long requisitionId,@NotNull Long vendorId,LocalDate expectedDeliveryDate,@NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal taxRate,@NotEmpty List<ItemReq> items){}
  public record ItemRes(Long id,String itemName,Integer quantity,BigDecimal unitPrice,BigDecimal lineTotal){}
  public record PORes(Long id,String poNumber,Long requisitionId,Long vendorId,String status,LocalDate expectedDeliveryDate,BigDecimal subtotal,BigDecimal taxAmount,BigDecimal totalAmount,List<ItemRes> items){}
  public record StatusReq(@NotBlank String status){}
}
