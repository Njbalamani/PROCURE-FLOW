package com.procureflow.invoices;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.BadRequestException;
import com.procureflow.invoices.dto.InvoiceDtos.*; import com.procureflow.invoices.entity.*; import com.procureflow.invoices.repository.*; import com.procureflow.invoices.service.InvoiceService;
import com.procureflow.purchaseorders.entity.POStatus; import com.procureflow.purchaseorders.entity.PurchaseOrder; import com.procureflow.purchaseorders.repository.PurchaseOrderRepository;
import com.procureflow.users.entity.Role; import com.procureflow.users.entity.User; import com.procureflow.users.repository.UserRepository;
import com.procureflow.vendors.entity.Vendor; import com.procureflow.vendors.repository.VendorRepository;
import org.junit.jupiter.api.Test; import org.springframework.security.access.AccessDeniedException;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.*; import static org.mockito.Mockito.*;
class InvoiceServiceTest {
  private final InvoiceRepository repo=mock(InvoiceRepository.class); private final PaymentRepository payRepo=mock(PaymentRepository.class);
  private final PurchaseOrderRepository poRepo=mock(PurchaseOrderRepository.class); private final VendorRepository vendorRepo=mock(VendorRepository.class);
  private final UserRepository users=mock(UserRepository.class); private final AuditService audit=mock(AuditService.class);
  private final InvoiceService svc=new InvoiceService(repo,payRepo,poRepo,vendorRepo,users,audit);
  private PurchaseOrder po(long id,long vendor,String total){ PurchaseOrder p=PurchaseOrder.builder().poNumber("PO-1").vendorId(vendor).status(POStatus.DELIVERED).totalAmount(new BigDecimal(total)).build(); p.setId(id); return p; }
  private Invoice invoice(long id,long vendor,String amount,InvoiceStatus status){ Invoice i=Invoice.builder().invoiceNumber("INV-1").purchaseOrderId(7L).vendorId(vendor).amount(new BigDecimal(amount)).invoiceDate(LocalDate.now()).status(status).build(); i.setId(id); return i; }
  private Payment payment(String amount){ return Payment.builder().invoiceId(1L).amount(new BigDecimal(amount)).paymentDate(LocalDate.now()).method("BANK").referenceNo("R1").status("COMPLETED").build(); }
  @Test void createRejectsCumulativeInvoicesBeyondPoTotal(){
    when(poRepo.findById(7L)).thenReturn(Optional.of(po(7,1,"100.00")));
    when(repo.sumActiveAmountByPurchaseOrderId(7L,InvoiceStatus.REJECTED)).thenReturn(new BigDecimal("90.00"));
    assertThrows(BadRequestException.class,()->svc.create(new CreateReq("INV-2",7L,1L,new BigDecimal("20.00"),LocalDate.now(),null),"a@x.com"));
    verify(repo,never()).save(any());
  }
  @Test void createRejectsVendorMismatch(){
    when(poRepo.findById(7L)).thenReturn(Optional.of(po(7,1,"100.00")));
    assertThrows(BadRequestException.class,()->svc.create(new CreateReq("INV-2",7L,2L,new BigDecimal("10.00"),LocalDate.now(),null),"a@x.com"));
  }
  @Test void vendorCannotInvoiceForAnotherVendor(){
    when(poRepo.findById(7L)).thenReturn(Optional.of(po(7,1,"100.00")));
    when(users.findByEmail("intruder@x.com")).thenReturn(Optional.of(User.builder().role(Role.VENDOR).build()));
    when(vendorRepo.findById(1L)).thenReturn(Optional.of(Vendor.builder().email("real@x.com").build()));
    assertThrows(AccessDeniedException.class,()->svc.create(new CreateReq("INV-2",7L,1L,new BigDecimal("10.00"),LocalDate.now(),null),"intruder@x.com"));
    verify(repo,never()).save(any());
  }
  @Test void partialPaymentMarksInvoicePartiallyPaid(){
    Invoice inv=invoice(1L,1,"100.00",InvoiceStatus.APPROVED);
    when(repo.findById(1L)).thenReturn(Optional.of(inv)); when(payRepo.findByInvoiceId(1L)).thenReturn(List.of());
    when(payRepo.save(any())).thenAnswer(i->i.getArgument(0));
    svc.pay(1L,new PaymentReq(new BigDecimal("40.00"),LocalDate.now(),"BANK","R1"),"a@x.com");
    assertEquals(InvoiceStatus.PARTIALLY_PAID, inv.getStatus()); verify(repo).save(inv);
  }
  @Test void paymentRejectsOverpayment(){
    Invoice inv=invoice(1L,1,"100.00",InvoiceStatus.PARTIALLY_PAID);
    when(repo.findById(1L)).thenReturn(Optional.of(inv)); when(payRepo.findByInvoiceId(1L)).thenReturn(List.of(payment("80.00")));
    assertThrows(BadRequestException.class,()->svc.pay(1L,new PaymentReq(new BigDecimal("30.00"),LocalDate.now(),"BANK","R2"),"a@x.com"));
    verify(payRepo,never()).save(any());
  }
  @Test void fullPaymentMarksInvoicePaid(){
    Invoice inv=invoice(1L,1,"100.00",InvoiceStatus.PARTIALLY_PAID);
    when(repo.findById(1L)).thenReturn(Optional.of(inv)); when(payRepo.findByInvoiceId(1L)).thenReturn(List.of(payment("60.00")));
    when(payRepo.save(any())).thenAnswer(i->i.getArgument(0));
    svc.pay(1L,new PaymentReq(new BigDecimal("40.00"),LocalDate.now(),"BANK","R3"),"a@x.com");
    assertEquals(InvoiceStatus.PAID, inv.getStatus());
  }
  @Test void paymentRejectsUnapprovedInvoice(){
    Invoice inv=invoice(1L,1,"100.00",InvoiceStatus.SUBMITTED);
    when(repo.findById(1L)).thenReturn(Optional.of(inv));
    assertThrows(BadRequestException.class,()->svc.pay(1L,new PaymentReq(new BigDecimal("10.00"),LocalDate.now(),"BANK","R4"),"a@x.com"));
  }
  @Test void statusRejectsDirectPaymentStatusChange(){
    Invoice inv=invoice(1L,1,"100.00",InvoiceStatus.VERIFIED);
    when(repo.findById(1L)).thenReturn(Optional.of(inv));
    assertThrows(BadRequestException.class,()->svc.status(1L,"PAID","a@x.com"));
  }
}
