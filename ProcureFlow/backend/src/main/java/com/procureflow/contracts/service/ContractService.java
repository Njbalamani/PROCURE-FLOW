package com.procureflow.contracts.service;
import com.procureflow.audit.service.AuditService; import com.procureflow.common.exception.*; import com.procureflow.common.validation.EnumParser;
import com.procureflow.contracts.dto.ContractDtos.*; import com.procureflow.contracts.entity.*; import com.procureflow.contracts.repository.VendorContractRepository;
import com.procureflow.vendors.entity.VendorStatus; import com.procureflow.vendors.repository.VendorRepository;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.scheduling.annotation.Scheduled; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate; import java.util.EnumSet; import java.util.Set; import java.util.UUID;
@Service @RequiredArgsConstructor
public class ContractService {
  private final VendorContractRepository repo; private final VendorRepository vendorRepo; private final AuditService audit;
  @Transactional public Res create(CreateReq req,String actor){
    var vendor=vendorRepo.findById(req.vendorId()).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
    if(vendor.getStatus()!=VendorStatus.ACTIVE) throw new BadRequestException("Vendor must be active to sign a contract");
    if(req.endDate().isBefore(req.startDate())) throw new BadRequestException("End date must be after start date");
    ContractStatus status=req.startDate().isAfter(LocalDate.now())?ContractStatus.DRAFT:ContractStatus.ACTIVE;
    VendorContract c=repo.save(VendorContract.builder().contractNumber("CTR-"+UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase()).vendorId(req.vendorId()).title(req.title()).terms(req.terms()).startDate(req.startDate()).endDate(req.endDate()).contractValue(req.contractValue()).status(status).build());
    audit.log(actor,"CREATE_CONTRACT","CONTRACT",c.getId(),c.getContractNumber()); return toDto(c);
  }
  @Transactional(readOnly=true) public Page<Res> list(Pageable p){ return repo.findAll(p).map(this::toDto); }
  @Transactional(readOnly=true) public Res get(Long id){ return toDto(repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Contract not found"))); }
  @Transactional public Res updateStatus(Long id,String status,String actor){ var c=repo.findById(id).orElseThrow(()->new ResourceNotFoundException("Contract not found")); c.setStatus(nextStatus(c.getStatus(),status)); audit.log(actor,"CONTRACT_STATUS","CONTRACT",id,status); return toDto(c); }
  @Scheduled(cron="0 0 * * * *") @Transactional public void expireContracts(){ repo.findByStatusAndEndDateBefore(ContractStatus.ACTIVE,LocalDate.now()).forEach(c->c.setStatus(ContractStatus.EXPIRED)); }
  private ContractStatus nextStatus(ContractStatus from,String target){
    ContractStatus to=EnumParser.parse(ContractStatus.class,target);
    Set<ContractStatus> allowed=switch(from){
      case DRAFT -> EnumSet.of(ContractStatus.ACTIVE,ContractStatus.TERMINATED);
      case ACTIVE -> EnumSet.of(ContractStatus.EXPIRED,ContractStatus.TERMINATED);
      default -> EnumSet.noneOf(ContractStatus.class);
    };
    if(!allowed.contains(to)) throw new BadRequestException("Invalid contract status transition: "+from+" -> "+to);
    return to;
  }
  private Res toDto(VendorContract c){ return new Res(c.getId(),c.getContractNumber(),c.getVendorId(),c.getTitle(),c.getTerms(),c.getStartDate(),c.getEndDate(),c.getContractValue(),c.getStatus().name(),c.getDocumentPath()); }
}
