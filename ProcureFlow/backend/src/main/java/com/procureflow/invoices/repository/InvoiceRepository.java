package com.procureflow.invoices.repository;
import com.procureflow.invoices.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
public interface InvoiceRepository extends JpaRepository<Invoice,Long> {
  @Query("select coalesce(sum(i.amount),0) from Invoice i where i.purchaseOrderId=:poId and i.status <> :rejected")
  BigDecimal sumActiveAmountByPurchaseOrderId(@Param("poId") Long purchaseOrderId, @Param("rejected") InvoiceStatus rejected);
}
