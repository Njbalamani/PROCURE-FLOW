package com.procureflow.approvals.dto;
import jakarta.validation.constraints.NotBlank; import java.time.Instant;
public class ApprovalDtos {
  public record DecisionRequest(@NotBlank String decision, String comment) {}
  public record ApprovalResponse(Long id,Long requisitionId,String approverEmail,String approverRole,Integer level,String status,String comment,Instant decidedAt) {}
}
