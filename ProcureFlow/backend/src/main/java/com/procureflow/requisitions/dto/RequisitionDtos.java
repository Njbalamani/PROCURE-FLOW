package com.procureflow.requisitions.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.List;
public class RequisitionDtos {
  public record ItemReq(@NotBlank String itemName,String specification,@NotNull @Min(1) Integer quantity,@NotNull @DecimalMin("0.0") BigDecimal estimatedUnitCost) {}
  public record CreateReq(@NotBlank String title,String description,@NotBlank String department,@NotEmpty List<ItemReq> items) {}
  public record ItemRes(Long id,String itemName,String specification,Integer quantity,BigDecimal estimatedUnitCost,BigDecimal estimatedTotalCost) {}
  public record RequisitionRes(Long id,String requisitionNumber,String title,String description,String department,String requestedBy,String status,BigDecimal totalEstimatedCost,List<ItemRes> items) {}
}
