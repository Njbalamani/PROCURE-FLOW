package com.procureflow.quotations.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*;
import com.procureflow.quotations.dto.QuotationDtos.*; import com.procureflow.quotations.entity.VendorQuotation; import com.procureflow.quotations.repository.VendorQuotationRepository;
import com.procureflow.requisitions.repository.PurchaseRequisitionRepository; import com.procureflow.users.entity.Role; import com.procureflow.users.repository.UserRepository; import com.procureflow.vendors.entity.VendorStatus; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.access.AccessDeniedException; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class QuotationService {
  private final VendorQuotationRepository repo; private final PurchaseRequisitionRepository reqRepo; private final VendorRepository vendorRepo; private final UserRepository users; private final AuditService audit;
  @Transactional public Res create(CreateReq req,String actor){
    reqRepo.findById(req.requisitionId()).orElseThrow(()->new ResourceNotFoundException("Requisition not found"));
    var vendor=vendorRepo.findById(req.vendorId()).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
    if(vendor.getStatus()!=VendorStatus.ACTIVE) throw new BadRequestException("Vendor must be active to submit a quotation");
    var actorRole=users.findByEmail(actor).map(u->u.getRole()).orElse(null);
    if(actorRole==Role.VENDOR && !actor.equalsIgnoreCase(vendor.getEmail())) throw new AccessDeniedException("You can only submit quotations for your own vendor account");
    var q=repo.save(VendorQuotation.builder().requisitionId(req.requisitionId()).vendorId(req.vendorId()).quotedAmount(req.quotedAmount()).deliveryDays(req.deliveryDays()).terms(req.terms()).validUntil(req.validUntil()).selected(false).build());
    audit.log(actor,"CREATE_QUOTATION","QUOTATION",q.getId(),String.valueOf(q.getQuotedAmount())); return toDto(q);
  }
  @Transactional(readOnly=true) public List<Res> byRequisition(Long requisitionId){ return repo.findByRequisitionId(requisitionId).stream().map(this::toDto).toList(); }
  @Transactional public Res select(Long id,String actor){
    var q=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Quotation not found"));
    repo.findByRequisitionId(q.getRequisitionId()).forEach(x->{ x.setSelected(x.getId().equals(id)); repo.save(x); });
    audit.log(actor,"SELECT_QUOTATION","QUOTATION",id,"selected"); return toDto(repo.findById(id).orElseThrow());
  }
  private Res toDto(VendorQuotation q){ return new Res(q.getId(),q.getRequisitionId(),q.getVendorId(),q.getQuotedAmount(),q.getDeliveryDays(),q.getTerms(),q.getValidUntil(),q.isSelected()); }
}
