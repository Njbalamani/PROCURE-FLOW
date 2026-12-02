package com.procureflow.users.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.common.exception.BadRequestException; import com.procureflow.users.dto.DepartmentDtos.*;
import com.procureflow.users.entity.Department; import com.procureflow.users.repository.DepartmentRepository;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor; import org.springframework.data.domain.Sort; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/departments") @RequiredArgsConstructor
public class DepartmentController {
  private final DepartmentRepository repo;
  @GetMapping public ApiResponse<List<DepartmentResponse>> list(){ return ApiResponse.ok(repo.findAll(Sort.by("name")).stream().map(this::toDto).toList()); }
  @PostMapping @PreAuthorize("hasRole('SUPER_ADMIN')") public ApiResponse<DepartmentResponse> create(@Valid @RequestBody CreateDepartmentRequest req){
    if(repo.existsByNameIgnoreCase(req.name())) throw new BadRequestException("Department name exists");
    return ApiResponse.ok("Created",toDto(repo.save(Department.builder().name(req.name()).description(req.description()).build())));
  }
  private DepartmentResponse toDto(Department d){ return new DepartmentResponse(d.getId(),d.getName(),d.getDescription()); }
}
