package com.procureflow.users.controller;
import com.procureflow.common.dto.ApiResponse; import com.procureflow.common.validation.EnumParser;
import com.procureflow.users.dto.UserDtos.*; import com.procureflow.users.entity.*; import com.procureflow.users.repository.*; import com.procureflow.common.exception.*;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/users") @RequiredArgsConstructor
public class UserController {
  private final UserRepository users; private final DepartmentRepository depts; private final PasswordEncoder encoder;
  @GetMapping @PreAuthorize("hasRole('SUPER_ADMIN')") @Transactional(readOnly=true) public ApiResponse<List<UserResponse>> list(){ return ApiResponse.ok(users.findAll().stream().map(this::toDto).toList()); }
  @PostMapping @PreAuthorize("hasRole('SUPER_ADMIN')") public ApiResponse<UserResponse> create(@Valid @RequestBody CreateUserRequest req){
    if(users.existsByEmail(req.email())) throw new BadRequestException("Email already exists");
    Department d = req.departmentId()==null? null : depts.findById(req.departmentId()).orElseThrow(()->new ResourceNotFoundException("Department not found"));
    User u=users.save(User.builder().fullName(req.fullName()).email(req.email()).password(encoder.encode(req.password())).role(EnumParser.parse(Role.class,req.role())).department(d).active(true).build());
    return ApiResponse.ok("Created", toDto(u));
  }
  private UserResponse toDto(User u){ return new UserResponse(u.getId(),u.getFullName(),u.getEmail(),u.getRole().name(),u.getDepartment()==null?null:u.getDepartment().getId(),u.isActive()); }
}
