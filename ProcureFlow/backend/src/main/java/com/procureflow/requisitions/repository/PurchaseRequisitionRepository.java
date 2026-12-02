package com.procureflow.requisitions.repository;
import com.procureflow.requisitions.entity.PurchaseRequisition; import org.springframework.data.domain.Page; import org.springframework.data.domain.Pageable; import org.springframework.data.jpa.repository.JpaRepository;
public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition,Long> {
  Page<PurchaseRequisition> findByRequestedBy(String requestedBy,Pageable pageable);
  Page<PurchaseRequisition> findByDepartment(String department,Pageable pageable);
}
