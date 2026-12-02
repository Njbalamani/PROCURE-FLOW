package com.procureflow.purchaseorders.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*; import com.procureflow.common.validation.EnumParser;
import com.procureflow.purchaseorders.dto.PODtos.*; import com.procureflow.purchaseorders.entity.*; import com.procureflow.purchaseorders.repository.PurchaseOrderRepository;
import com.procureflow.requisitions.entity.*; import com.procureflow.requisitions.repository.PurchaseRequisitionRepository; import com.procureflow.vendors.entity.VendorStatus; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.apache.pdfbox.pdmodel.*; import org.apache.pdfbox.pdmodel.common.PDRectangle; import org.apache.pdfbox.pdmodel.font.PDType1Font; import org.apache.pdfbox.pdmodel.font.Standard14Fonts; import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.springframework.data.domain.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream; import java.math.BigDecimal; import java.util.*;
@Service @RequiredArgsConstructor
public class PurchaseOrderService {
  private final PurchaseOrderRepository repo; private final PurchaseRequisitionRepository reqRepo; private final VendorRepository vendorRepo; private final AuditService audit;
  @Transactional public PORes create(CreateReq req,String actor){
    PurchaseRequisition pr=reqRepo.findById(req.requisitionId()).orElseThrow(()->new ResourceNotFoundException("Requisition not found"));
    if(pr.getStatus()!=RequisitionStatus.APPROVED) throw new BadRequestException("Requisition must be approved before PO creation");
    var vendor=vendorRepo.findById(req.vendorId()).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
    if(vendor.getStatus()!=VendorStatus.ACTIVE) throw new BadRequestException("Vendor must be active to receive a purchase order");
    validateAgainstRequisition(pr,req.items());
    PurchaseOrder po=PurchaseOrder.builder().poNumber("PO-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase()).requisitionId(req.requisitionId()).vendorId(req.vendorId()).status(POStatus.ISSUED).expectedDeliveryDate(req.expectedDeliveryDate()).subtotal(BigDecimal.ZERO).taxAmount(BigDecimal.ZERO).totalAmount(BigDecimal.ZERO).build();
    for(var i:req.items()){ var lt=i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())); po.getItems().add(PurchaseOrderItem.builder().purchaseOrder(po).itemName(i.itemName()).quantity(i.quantity()).unitPrice(i.unitPrice()).lineTotal(lt).build()); po.setSubtotal(po.getSubtotal().add(lt)); }
    po.setTaxAmount(po.getSubtotal().multiply(req.taxRate())); po.setTotalAmount(po.getSubtotal().add(po.getTaxAmount()));
    if(po.getTotalAmount().compareTo(pr.getTotalEstimatedCost())>0) throw new BadRequestException("Purchase order total exceeds approved requisition total");
    repo.save(po); pr.setStatus(RequisitionStatus.ORDERED); audit.log(actor,"CREATE_PO","PURCHASE_ORDER",po.getId(),po.getPoNumber()); return toDto(po);
  }
  @Transactional(readOnly=true) public Page<PORes> list(Pageable p){ return repo.findAll(p).map(this::toDto); }
  @Transactional(readOnly=true) public PORes get(Long id){ return toDto(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("PO not found"))); }
  @Transactional public PORes updateStatus(Long id,String status,String actor){ var po=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("PO not found")); po.setStatus(nextStatus(po.getStatus(),status)); audit.log(actor,"PO_STATUS","PURCHASE_ORDER",id,status); return toDto(po); }
  @Transactional(readOnly=true) public byte[] pdf(Long id){
    var po=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("PO not found"));
    try(PDDocument doc=new PDDocument(); ByteArrayOutputStream out=new ByteArrayOutputStream()){
      PDPage page=new PDPage(PDRectangle.LETTER); doc.addPage(page);
      try(PDPageContentStream cs=new PDPageContentStream(doc,page)){
        cs.beginText(); cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),18); cs.newLineAtOffset(50,740); cs.showText("ProcureFlow Purchase Order"); cs.endText();
        cs.beginText(); cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),12); cs.newLineAtOffset(50,710); cs.showText("PO: "+po.getPoNumber()+"  Vendor: "+po.getVendorId()+"  Status: "+po.getStatus()); cs.endText();
        int y=680; for(var item:po.getItems()){ cs.beginText(); cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA),10); cs.newLineAtOffset(50,y); cs.showText(item.getItemName()+" x"+item.getQuantity()+" @ "+item.getUnitPrice()+" = "+item.getLineTotal()); cs.endText(); y-=16; }
        cs.beginText(); cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD),12); cs.newLineAtOffset(50,Math.max(50,y-20)); cs.showText("Total: "+po.getTotalAmount()); cs.endText();
      }
      doc.save(out); return out.toByteArray();
    } catch(Exception e){ throw new IllegalStateException("Could not generate PDF", e); }
  }
  private void validateAgainstRequisition(PurchaseRequisition pr,List<ItemReq> items){
    if(items.size()!=pr.getItems().size()) throw new BadRequestException("Purchase order must contain every approved requisition item");
    Map<String,RequisitionItem> approved=new HashMap<>();
    for(var item:pr.getItems()) approved.put(item.getItemName(),item);
    for(var item:items){
      var source=approved.get(item.itemName());
      if(source==null) throw new BadRequestException("Item not in approved requisition: "+item.itemName());
      if(!source.getQuantity().equals(item.quantity())) throw new BadRequestException("Quantity mismatch for item: "+item.itemName());
      if(item.unitPrice().compareTo(source.getEstimatedUnitCost())>0) throw new BadRequestException("Unit price exceeds approved estimate for item: "+item.itemName());
    }
  }
  private POStatus nextStatus(POStatus from,String target){
    POStatus to=EnumParser.parse(POStatus.class,target);
    Set<POStatus> allowed=switch(from){
      case DRAFT -> EnumSet.of(POStatus.ISSUED,POStatus.CANCELLED);
      case ISSUED -> EnumSet.of(POStatus.ACKNOWLEDGED,POStatus.CANCELLED);
      case ACKNOWLEDGED -> EnumSet.of(POStatus.IN_DELIVERY,POStatus.CANCELLED);
      case IN_DELIVERY -> EnumSet.of(POStatus.DELIVERED);
      default -> EnumSet.noneOf(POStatus.class);
    };
    if(!allowed.contains(to)) throw new BadRequestException("Invalid PO status transition: "+from+" -> "+to);
    return to;
  }
  private PORes toDto(PurchaseOrder po){ return new PORes(po.getId(),po.getPoNumber(),po.getRequisitionId(),po.getVendorId(),po.getStatus().name(),po.getExpectedDeliveryDate(),po.getSubtotal(),po.getTaxAmount(),po.getTotalAmount(),po.getItems().stream().map(i->new ItemRes(i.getId(),i.getItemName(),i.getQuantity(),i.getUnitPrice(),i.getLineTotal())).toList()); }
}
