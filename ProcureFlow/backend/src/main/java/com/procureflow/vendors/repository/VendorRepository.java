package com.procureflow.vendors.repository;
import com.procureflow.vendors.entity.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface VendorRepository extends JpaRepository<Vendor,Long> {
  Page<Vendor> findByCompanyNameContainingIgnoreCase(String q, Pageable p);
  boolean existsByEmailIgnoreCase(String email);
  boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
