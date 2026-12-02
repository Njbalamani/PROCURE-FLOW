package com.procureflow.contracts.repository;
import com.procureflow.contracts.entity.*; import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate; import java.util.List;
public interface VendorContractRepository extends JpaRepository<VendorContract,Long> {
  List<VendorContract> findByStatusAndEndDateBefore(ContractStatus status, LocalDate date);
}
