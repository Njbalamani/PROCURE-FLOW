package com.procureflow.audit.service;
import com.procureflow.audit.entity.AuditLog; import com.procureflow.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class AuditService {
  private final AuditLogRepository repo;
  public void log(String actor,String action,String entityType,Long entityId,String details){ repo.save(AuditLog.builder().actorEmail(actor).action(action).entityType(entityType).entityId(entityId).details(details).build()); }
}
