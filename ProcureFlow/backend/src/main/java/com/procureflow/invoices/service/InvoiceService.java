package com.procureflow.invoices.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*; import com.procureflow.common.validation.EnumParser;
import com.procureflow.invoices.dto.InvoiceDtos.*; import com.procureflow.invoices.entity.*; import com.procureflow.invoices.repository.*;
import com.procureflow.purchaseorders.entity.POStatus; import com.procureflow.purchaseorders.repository.PurchaseOrderRepository;
import com.procureflow.users.entity.Role; import com.procureflow.users.repository.UserRepository; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.util.EnumSet; import java.util.List; import java.util.Set;
@Service @RequiredArgsConstructor
public class InvoiceService {
  private final InvoiceRepository repo; private final PaymentRepository payRepo; private final PurchaseOrderRepository poRepo; private final VendorRepository vendorRepo; private final UserRepository users; private final AuditService audit;
  @Transactional public Res create(CreateReq req,String actor){
    var po=poRepo.findById(req.purchaseOrderId()).orElseThrow(()->new ResourceNotFoundException("PO not found"));
    if(po.getStatus()==POStatus.DRAFT || po.getStatus()==POStatus.CANCELLED) throw new BadRequestException("Cannot invoice a draft or cancelled purchase order");
    if(!po.getVendorId().equals(req.vendorId())) throw new BadRequestException("Vendor mismatch");
    var actorRole=users.findByEmail(actor).map(u->u.getRole()).orElse(null);
    if(actorRole==Role.VENDOR){
      var vendor=vendorRepo.findById(req.vendorId()).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
      if(!actor.equalsIgnoreCase(vendor.getEmail())) throw new AccessDeniedException("You can only create invoices for your own vendor account");
    }
    BigDecimal alreadyInvoiced=repo.sumActiveAmountByPurchaseOrderId(po.getId(),InvoiceStatus.REJECTED);
    if(alreadyInvoiced.add(req.amount()).compareTo(po.getTotalAmount())>0) throw new BadRequestException("Cumulative invoices exceed PO total");
    var inv=repo.save(Invoice.builder().invoiceNumber(req.invoiceNumber()).purchaseOrderId(req.purchaseOrderId()).vendorId(req.vendorId()).amount(req.amount()).invoiceDate(req.invoiceDate()).dueDate(req.dueDate()).status(InvoiceStatus.SUBMITTED).build());
    audit.log(actor,"CREATE_INVOICE","INVOICE",inv.getId(),inv.getInvoiceNumber()); return toDto(inv);
  }
  @Transactional(readOnly=true) public Page<Res> list(Pageable p){ return repo.findAll(p).map(this::toDto); }
  @Transactional public Res status(Long id,String status,String actor){ var inv=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Invoice not found")); inv.setStatus(nextStatus(inv.getStatus(),status)); audit.log(actor,"INVOICE_STATUS","INVOICE",id,status); return toDto(inv); }
  @Transactional public PaymentRes pay(Long invoiceId,PaymentReq req,String actor){
    var inv=repo.findById(invoiceId).orElseThrow(()->new ResourceNotFoundException("Invoice not found"));
    if(inv.getStatus()!=InvoiceStatus.APPROVED && inv.getStatus()!=InvoiceStatus.PARTIALLY_PAID) throw new BadRequestException("Invoice must be approved before payment");
    BigDecimal paid=payRepo.findByInvoiceId(invoiceId).stream().filter(p->"COMPLETED".equals(p.getStatus())).map(Payment::getAmount).reduce(BigDecimal.ZERO,BigDecimal::add);
    BigDecimal remaining=inv.getAmount().subtract(paid);
    if(remaining.signum()<=0) throw new BadRequestException("Invoice is already fully paid");
    if(req.amount().compareTo(remaining)>0) throw new BadRequestException("Payment exceeds outstanding balance of "+remaining);
    var p=payRepo.save(Payment.builder().invoiceId(invoiceId).amount(req.amount()).paymentDate(req.paymentDate()).method(req.method()).referenceNo(req.referenceNo()).status("COMPLETED").build());
    inv.setStatus(req.amount().compareTo(remaining)==0?InvoiceStatus.PAID:InvoiceStatus.PARTIALLY_PAID); repo.save(inv);
    audit.log(actor,"CREATE_PAYMENT","PAYMENT",p.getId(),req.referenceNo()); return toPay(p);
  }
  @Transactional(readOnly=true) public List<PaymentRes> payments(Long invoiceId){ return payRepo.findByInvoiceId(invoiceId).stream().map(this::toPay).toList(); }
  private InvoiceStatus nextStatus(InvoiceStatus from,String target){
    InvoiceStatus to=EnumParser.parse(InvoiceStatus.class,target);
    if(to==InvoiceStatus.PAID || to==InvoiceStatus.PARTIALLY_PAID) throw new BadRequestException("Payment status is managed by the payments endpoint");
    Set<InvoiceStatus> allowed=switch(from){
      case SUBMITTED -> EnumSet.of(InvoiceStatus.VERIFIED,InvoiceStatus.REJECTED);
      case VERIFIED -> EnumSet.of(InvoiceStatus.APPROVED,InvoiceStatus.REJECTED);
      default -> EnumSet.noneOf(InvoiceStatus.class);
    };
    if(!allowed.contains(to)) throw new BadRequestException("Invalid invoice status transition: "+from+" -> "+to);
    return to;
  }
  private Res toDto(Invoice i){ return new Res(i.getId(),i.getInvoiceNumber(),i.getPurchaseOrderId(),i.getVendorId(),i.getAmount(),i.getInvoiceDate(),i.getDueDate(),i.getStatus().name()); }
  private PaymentRes toPay(Payment p){ return new PaymentRes(p.getId(),p.getInvoiceId(),p.getAmount(),p.getPaymentDate(),p.getMethod(),p.getReferenceNo(),p.getStatus()); }
}
