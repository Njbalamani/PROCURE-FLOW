package com.procureflow.requisitions;
import com.procureflow.audit.service.AuditService; import com.procureflow.requisitions.dto.RequisitionDtos.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository; import com.procureflow.requisitions.service.RequisitionService;
import com.procureflow.approvals.service.ApprovalService; import com.procureflow.users.repository.UserRepository;
import org.junit.jupiter.api.Test; import java.math.BigDecimal; import java.util.List;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
class RequisitionServiceTest {
  @Test void createComputesTotal(){
    PurchaseRequisitionRepository repo=mock(PurchaseRequisitionRepository.class); UserRepository users=mock(UserRepository.class); AuditService audit=mock(AuditService.class); ApprovalService appr=mock(ApprovalService.class);
    when(repo.save(any())).thenAnswer(i->i.getArgument(0));
    RequisitionService svc=new RequisitionService(repo,users,audit,appr);
    var res=svc.create(new CreateReq("T","D","IT", List.of(new ItemReq("Item", "spec", 2, new BigDecimal("10.00")))), "u@x");
    assertEquals(new BigDecimal("20.00"), res.totalEstimatedCost());
  }
}
