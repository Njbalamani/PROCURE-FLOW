package com.procureflow.approvals;
import com.procureflow.approvals.entity.*; import com.procureflow.approvals.repository.ApprovalRepository; import com.procureflow.approvals.service.ApprovalService;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.BadRequestException; import com.procureflow.notifications.service.NotificationService;
import com.procureflow.requisitions.entity.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository;
import com.procureflow.users.entity.*; import com.procureflow.users.repository.UserRepository;
import org.junit.jupiter.api.Test; import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal; import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*;
class ApprovalServiceTest {
  private final ApprovalRepository repo=mock(ApprovalRepository.class); private final PurchaseRequisitionRepository reqRepo=mock(PurchaseRequisitionRepository.class);
  private final UserRepository users=mock(UserRepository.class); private final AuditService audit=mock(AuditService.class); private final NotificationService notify=mock(NotificationService.class);
  private final ApprovalService svc=new ApprovalService(repo,reqRepo,users,audit,notify);
  private Approval approval(long id,String email,String role,int level){ Approval a=Approval.builder().requisitionId(5L).approverEmail(email).approverRole(role).level(level).status(ApprovalStatus.PENDING).build(); a.setId(id); return a; }
  private PurchaseRequisition requisition(){ PurchaseRequisition pr=PurchaseRequisition.builder().requisitionNumber("REQ-1").requestedBy("employee@x.com").status(RequisitionStatus.UNDER_APPROVAL).totalEstimatedCost(BigDecimal.TEN).build(); pr.setId(5L); return pr; }
  @Test void rejectsActorWhoIsNotAssignedApprover(){
    Approval a=approval(1,"manager@x.com","DEPARTMENT_MANAGER",1);
    when(repo.findById(1L)).thenReturn(Optional.of(a)); when(reqRepo.findById(5L)).thenReturn(Optional.of(requisition()));
    when(users.findByEmail("other@x.com")).thenReturn(Optional.of(User.builder().role(Role.EMPLOYEE).build()));
    assertThrows(AccessDeniedException.class,()->svc.decide(1L,"APPROVE","ok","other@x.com"));
  }
  @Test void rejectsOutOfOrderApproval(){
    Approval first=approval(1,"manager@x.com","DEPARTMENT_MANAGER",1); Approval second=approval(2,"procurement@x.com","PROCUREMENT_MANAGER",2);
    when(repo.findById(2L)).thenReturn(Optional.of(second)); when(reqRepo.findById(5L)).thenReturn(Optional.of(requisition()));
    when(users.findByEmail("procurement@x.com")).thenReturn(Optional.of(User.builder().role(Role.PROCUREMENT_MANAGER).build()));
    when(repo.findByRequisitionIdOrderByLevelAsc(5L)).thenReturn(List.of(first,second));
    assertThrows(BadRequestException.class,()->svc.decide(2L,"APPROVE","ok","procurement@x.com"));
  }
  @Test void firstApprovalMovesToNextApprover(){
    Approval first=approval(1,"manager@x.com","DEPARTMENT_MANAGER",1); Approval second=approval(2,"procurement@x.com","PROCUREMENT_MANAGER",2); PurchaseRequisition pr=requisition();
    when(repo.findById(1L)).thenReturn(Optional.of(first)); when(reqRepo.findById(5L)).thenReturn(Optional.of(pr));
    when(users.findByEmail("manager@x.com")).thenReturn(Optional.of(User.builder().role(Role.DEPARTMENT_MANAGER).build()));
    when(repo.findByRequisitionIdOrderByLevelAsc(5L)).thenReturn(List.of(first,second));
    svc.decide(1L,"APPROVE","ok","manager@x.com");
    assertEquals(ApprovalStatus.APPROVED, first.getStatus()); assertEquals(RequisitionStatus.UNDER_APPROVAL, pr.getStatus());
    verify(notify).notifyUser(eq("procurement@x.com"),anyString(),contains("REQ-1"));
  }
  @Test void rejectionCancelsRemainingLevels(){
    Approval first=approval(1,"manager@x.com","DEPARTMENT_MANAGER",1); Approval second=approval(2,"procurement@x.com","PROCUREMENT_MANAGER",2); PurchaseRequisition pr=requisition();
    when(repo.findById(1L)).thenReturn(Optional.of(first)); when(reqRepo.findById(5L)).thenReturn(Optional.of(pr));
    when(users.findByEmail("manager@x.com")).thenReturn(Optional.of(User.builder().role(Role.DEPARTMENT_MANAGER).build()));
    when(repo.findByRequisitionIdOrderByLevelAsc(5L)).thenReturn(List.of(first,second));
    svc.decide(1L,"REJECT","too expensive","manager@x.com");
    assertEquals(ApprovalStatus.REJECTED, first.getStatus()); assertEquals(ApprovalStatus.CANCELLED, second.getStatus()); assertEquals(RequisitionStatus.REJECTED, pr.getStatus());
  }
  @Test void rejectsUnknownDecision(){
    Approval first=approval(1,"manager@x.com","DEPARTMENT_MANAGER",1);
    when(repo.findById(1L)).thenReturn(Optional.of(first)); when(reqRepo.findById(5L)).thenReturn(Optional.of(requisition()));
    assertThrows(BadRequestException.class,()->svc.decide(1L,"MAYBE","", "manager@x.com"));
  }
}
