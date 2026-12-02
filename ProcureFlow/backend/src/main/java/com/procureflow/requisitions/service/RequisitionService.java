package com.procureflow.requisitions.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*;
import com.procureflow.requisitions.dto.RequisitionDtos.*; import com.procureflow.requisitions.entity.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository;
import com.procureflow.approvals.service.ApprovalService; import com.procureflow.users.entity.Role; import com.procureflow.users.entity.User; import com.procureflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.util.UUID;
@Service @RequiredArgsConstructor
public class RequisitionService {
  private final PurchaseRequisitionRepository repo; private final UserRepository users; private final AuditService audit; private final ApprovalService approvalService;
  @Transactional public RequisitionRes create(CreateReq req, String actor){
    PurchaseRequisition pr=PurchaseRequisition.builder().requisitionNumber("REQ-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase()).title(req.title()).description(req.description()).department(req.department()).requestedBy(actor).status(RequisitionStatus.UNDER_APPROVAL).totalEstimatedCost(BigDecimal.ZERO).build();
    for(var i:req.items()){ var t=i.estimatedUnitCost().multiply(BigDecimal.valueOf(i.quantity())); pr.getItems().add(RequisitionItem.builder().requisition(pr).itemName(i.itemName()).specification(i.specification()).quantity(i.quantity()).estimatedUnitCost(i.estimatedUnitCost()).estimatedTotalCost(t).build()); pr.setTotalEstimatedCost(pr.getTotalEstimatedCost().add(t)); }
    repo.save(pr); approvalService.createApprovalChain(pr); audit.log(actor,"CREATE_REQUISITION","REQUISITION",pr.getId(),pr.getRequisitionNumber()); return toDto(pr);
  }
  @Transactional(readOnly=true) public Page<RequisitionRes> list(Pageable p,String actor){
    User user=users.findByEmail(actor).orElseThrow(()->new AccessDeniedException("Unknown user"));
    Page<PurchaseRequisition> page=switch(user.getRole()){
      case SUPER_ADMIN,PROCUREMENT_MANAGER,FINANCE_OFFICER -> repo.findAll(p);
      case DEPARTMENT_MANAGER -> repo.findByDepartment(departmentOf(user),p);
      case EMPLOYEE -> repo.findByRequestedBy(actor,p);
      default -> throw new AccessDeniedException("Not permitted to view requisitions");
    };
    return page.map(this::toDto);
  }
  @Transactional(readOnly=true) public RequisitionRes get(Long id,String actor){
    PurchaseRequisition pr=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Requisition not found"));
    User user=users.findByEmail(actor).orElseThrow(()->new AccessDeniedException("Unknown user"));
    boolean allowed=switch(user.getRole()){
      case SUPER_ADMIN,PROCUREMENT_MANAGER,FINANCE_OFFICER -> true;
      case DEPARTMENT_MANAGER -> departmentOf(user).equalsIgnoreCase(pr.getDepartment());
      case EMPLOYEE -> actor.equalsIgnoreCase(pr.getRequestedBy());
      default -> false;
    };
    if(!allowed) throw new AccessDeniedException("Not permitted to view this requisition");
    return toDto(pr);
  }
  private String departmentOf(User user){ return user.getDepartment()==null?"":user.getDepartment().getName(); }
  private RequisitionRes toDto(PurchaseRequisition pr){ return new RequisitionRes(pr.getId(),pr.getRequisitionNumber(),pr.getTitle(),pr.getDescription(),pr.getDepartment(),pr.getRequestedBy(),pr.getStatus().name(),pr.getTotalEstimatedCost(),pr.getItems().stream().map(i->new ItemRes(i.getId(),i.getItemName(),i.getSpecification(),i.getQuantity(),i.getEstimatedUnitCost(),i.getEstimatedTotalCost())).toList()); }
}
