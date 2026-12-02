package com.procureflow.quotations.repository;
import com.procureflow.quotations.entity.VendorQuotation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface VendorQuotationRepository extends JpaRepository<VendorQuotation,Long> { List<VendorQuotation> findByRequisitionId(Long requisitionId); }
