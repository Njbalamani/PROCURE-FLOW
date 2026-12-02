package com.procureflow.invoices.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public class InvoiceDtos {
  public record CreateReq(@NotBlank String invoiceNumber,@NotNull Long purchaseOrderId,@NotNull Long vendorId,@NotNull @DecimalMin("0.0") BigDecimal amount,@NotNull LocalDate invoiceDate,LocalDate dueDate){}
  public record Res(Long id,String invoiceNumber,Long purchaseOrderId,Long vendorId,BigDecimal amount,LocalDate invoiceDate,LocalDate dueDate,String status){}
  public record StatusReq(@NotBlank String status){}
  public record PaymentReq(@NotNull @DecimalMin("0.01") BigDecimal amount,@NotNull LocalDate paymentDate,@NotBlank String method,@NotBlank String referenceNo){}
  public record PaymentRes(Long id,Long invoiceId,BigDecimal amount,LocalDate paymentDate,String method,String referenceNo,String status){}
}
