package com.procureflow.audit.repository;
import com.procureflow.audit.entity.AuditLog; import org.springframework.data.jpa.repository.JpaRepository;
public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {}
