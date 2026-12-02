package com.procureflow.approvals.repository;
import com.procureflow.approvals.entity.Approval; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ApprovalRepository extends JpaRepository<Approval,Long> { List<Approval> findByRequisitionIdOrderByLevelAsc(Long requisitionId); }
