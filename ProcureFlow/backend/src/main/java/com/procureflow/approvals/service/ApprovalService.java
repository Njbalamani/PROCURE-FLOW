package com.procureflow.approvals.service;
import com.procureflow.approvals.dto.ApprovalDtos.*; import com.procureflow.approvals.entity.*; import com.procureflow.approvals.repository.ApprovalRepository;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*; import com.procureflow.notifications.service.NotificationService;
import com.procureflow.requisitions.entity.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository;
import com.procureflow.users.entity.Role; import com.procureflow.users.entity.User; import com.procureflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.access.AccessDeniedException; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.time.Instant; import java.util.List;
@Service @RequiredArgsConstructor
public class ApprovalService {
  private final ApprovalRepository repo; private final PurchaseRequisitionRepository reqRepo; private final UserRepository users; private final AuditService audit; private final NotificationService notify;
  @Transactional public void createApprovalChain(PurchaseRequisition pr){
    repo.save(Approval.builder().requisitionId(pr.getId()).approverEmail("manager@procureflow.local").approverRole("DEPARTMENT_MANAGER").level(1).status(ApprovalStatus.PENDING).approvalLimit(new BigDecimal("10000")).build());
    repo.save(Approval.builder().requisitionId(pr.getId()).approverEmail("procurement@procureflow.local").approverRole("PROCUREMENT_MANAGER").level(2).status(ApprovalStatus.PENDING).approvalLimit(new BigDecimal("100000")).build());
    notify.notifyUser("manager@procureflow.local","Requisition pending approval", pr.getRequisitionNumber()+" requires approval");
  }
  @Transactional(readOnly=true) public List<ApprovalResponse> listForRequisition(Long requisitionId,String actor){
    PurchaseRequisition pr=reqRepo.findById(requisitionId).orElseThrow(()->new ResourceNotFoundException("Requisition not found"));
    User user=users.findByEmail(actor).orElseThrow(()->new AccessDeniedException("Unknown user"));
    boolean allowed=switch(user.getRole()){
      case SUPER_ADMIN,PROCUREMENT_MANAGER,FINANCE_OFFICER -> true;
      case DEPARTMENT_MANAGER -> (user.getDepartment()==null?"":user.getDepartment().getName()).equalsIgnoreCase(pr.getDepartment());
      case EMPLOYEE -> actor.equalsIgnoreCase(pr.getRequestedBy());
      default -> false;
    };
    if(!allowed) throw new AccessDeniedException("Not permitted to view this approval chain");
    return repo.findByRequisitionIdOrderByLevelAsc(requisitionId).stream().map(this::toDto).toList();
  }
  @Transactional public ApprovalResponse decide(Long approvalId,String decision,String comment,String actor){
    Approval a=repo.findById(approvalId).orElseThrow(()->new ResourceNotFoundException("Approval not found"));
    if(a.getStatus()!=ApprovalStatus.PENDING) throw new BadRequestException("Approval already decided");
    PurchaseRequisition pr=reqRepo.findById(a.getRequisitionId()).orElseThrow(()->new ResourceNotFoundException("Requisition not found"));
    if(pr.getStatus()!=RequisitionStatus.UNDER_APPROVAL) throw new BadRequestException("Requisition is not awaiting approval");
    boolean approve;
    if("APPROVE".equalsIgnoreCase(decision)) approve=true;
    else if("REJECT".equalsIgnoreCase(decision)) approve=false;
    else throw new BadRequestException("Decision must be APPROVE or REJECT");
    boolean superAdmin=users.findByEmail(actor).map(u->u.getRole()==Role.SUPER_ADMIN).orElse(false);
    if(!actor.equalsIgnoreCase(a.getApproverEmail()) && !superAdmin) throw new AccessDeniedException("You are not the assigned approver");
    var chain=repo.findByRequisitionIdOrderByLevelAsc(pr.getId());
    boolean earlierPending=chain.stream().anyMatch(x->!x.getId().equals(a.getId()) && x.getLevel()<a.getLevel() && x.getStatus()==ApprovalStatus.PENDING);
    if(earlierPending) throw new BadRequestException("Previous approval level is still pending");
    if(!approve){
      a.setStatus(ApprovalStatus.REJECTED);
      chain.stream().filter(x->!x.getId().equals(a.getId()) && x.getStatus()==ApprovalStatus.PENDING).forEach(x->{ x.setStatus(ApprovalStatus.CANCELLED); repo.save(x); });
      pr.setStatus(RequisitionStatus.REJECTED); notify.notifyUser(pr.getRequestedBy(),"Requisition rejected",pr.getRequisitionNumber()+" was rejected: "+safe(comment));
    } else {
      a.setStatus(ApprovalStatus.APPROVED);
      boolean allApproved=chain.stream().allMatch(x->x.getId().equals(a.getId()) || x.getStatus()==ApprovalStatus.APPROVED);
      if(allApproved){ pr.setStatus(RequisitionStatus.APPROVED); notify.notifyUser(pr.getRequestedBy(),"Requisition approved",pr.getRequisitionNumber()+" approved"); }
      else { pr.setStatus(RequisitionStatus.UNDER_APPROVAL); chain.stream().filter(x->!x.getId().equals(a.getId()) && x.getStatus()==ApprovalStatus.PENDING).findFirst().ifPresent(next->notify.notifyUser(next.getApproverEmail(),"Approval required",pr.getRequisitionNumber()+" needs your approval")); }
    }
    a.setComment(comment); a.setDecidedAt(Instant.now()); repo.save(a);
    audit.log(actor,"APPROVAL_DECISION","APPROVAL",a.getId(),decision); return toDto(a);
  }
  private String safe(String value){ return value==null||value.isBlank()?"no comment":value; }
  private ApprovalResponse toDto(Approval a){ return new ApprovalResponse(a.getId(),a.getRequisitionId(),a.getApproverEmail(),a.getApproverRole(),a.getLevel(),a.getStatus().name(),a.getComment(),a.getDecidedAt()); }
}
