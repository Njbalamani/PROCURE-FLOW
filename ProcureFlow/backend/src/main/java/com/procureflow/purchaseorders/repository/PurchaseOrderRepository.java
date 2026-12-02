package com.procureflow.purchaseorders.repository;
import com.procureflow.purchaseorders.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
import java.math.BigDecimal; import java.util.Collection;
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder,Long> {
  @Query("select coalesce(sum(p.totalAmount),0) from PurchaseOrder p where p.status in :statuses")
  BigDecimal sumTotalAmountByStatusIn(@Param("statuses") Collection<POStatus> statuses);
}
