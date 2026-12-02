package com.procureflow.vendors.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*; import com.procureflow.common.validation.EnumParser;
import com.procureflow.vendors.dto.VendorDtos.*; import com.procureflow.vendors.entity.*; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.core.context.SecurityContextHolder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.util.EnumSet; import java.util.Set;
@Service @RequiredArgsConstructor
public class VendorService {
  private final VendorRepository repo; private final AuditService audit;
  @Transactional public VendorRes create(VendorReq req,String actor){
    if(repo.existsByEmailIgnoreCase(req.email())) throw new BadRequestException("Vendor email exists");
    Vendor v=repo.save(Vendor.builder().companyName(req.companyName()).contactPerson(req.contactPerson()).email(req.email()).phone(req.phone()).address(req.address()).taxId(req.taxId()).bankDetails(req.bankDetails()).category(req.category()).rating(req.rating()).status(VendorStatus.PENDING).build());
    audit.log(actor,"CREATE_VENDOR","VENDOR",v.getId(),v.getCompanyName()); return toDto(v);
  }
  @Transactional(readOnly=true) public Page<VendorRes> list(String q, Pageable p){ Page<Vendor> page=(q==null||q.isBlank())?repo.findAll(p):repo.findByCompanyNameContainingIgnoreCase(q,p); return page.map(this::toDto); }
  @Transactional(readOnly=true) public VendorRes get(Long id){ return toDto(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Vendor not found"))); }
  @Transactional public VendorRes update(Long id,VendorReq req,String actor){ Vendor v=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
    if(repo.existsByEmailIgnoreCaseAndIdNot(req.email(),id)) throw new BadRequestException("Vendor email exists");
    v.setCompanyName(req.companyName()); v.setContactPerson(req.contactPerson()); v.setEmail(req.email()); v.setPhone(req.phone()); v.setAddress(req.address()); v.setTaxId(req.taxId()); v.setBankDetails(req.bankDetails()); v.setCategory(req.category()); v.setRating(req.rating());
    audit.log(actor,"UPDATE_VENDOR","VENDOR",id,v.getCompanyName()); return toDto(v); }
  @Transactional public VendorRes updateStatus(Long id,String status,String actor){ Vendor v=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Vendor not found")); v.setStatus(nextStatus(v.getStatus(),status)); audit.log(actor,"VENDOR_STATUS","VENDOR",id,status); return toDto(v); }
  private VendorStatus nextStatus(VendorStatus from,String target){
    VendorStatus to=EnumParser.parse(VendorStatus.class,target);
    Set<VendorStatus> allowed=switch(from){
      case PENDING -> EnumSet.of(VendorStatus.ACTIVE,VendorStatus.BLACKLISTED);
      case ACTIVE -> EnumSet.of(VendorStatus.SUSPENDED,VendorStatus.BLACKLISTED);
      case SUSPENDED -> EnumSet.of(VendorStatus.ACTIVE,VendorStatus.BLACKLISTED);
      default -> EnumSet.noneOf(VendorStatus.class);
    };
    if(!allowed.contains(to)) throw new BadRequestException("Invalid vendor status transition: "+from+" -> "+to);
    return to;
  }
  private VendorRes toDto(Vendor v){ boolean sensitive=canViewSensitive(); return new VendorRes(v.getId(),v.getCompanyName(),v.getContactPerson(),v.getEmail(),v.getPhone(),v.getAddress(),sensitive?v.getTaxId():null,sensitive?v.getBankDetails():null,v.getCategory(),v.getRating(),v.getStatus().name()); }
  private boolean canViewSensitive(){
    var auth=SecurityContextHolder.getContext().getAuthentication();
    if(auth==null) return false;
    return auth.getAuthorities().stream().anyMatch(a->Set.of("ROLE_SUPER_ADMIN","ROLE_PROCUREMENT_MANAGER","ROLE_FINANCE_OFFICER").contains(a.getAuthority()));
  }
}
