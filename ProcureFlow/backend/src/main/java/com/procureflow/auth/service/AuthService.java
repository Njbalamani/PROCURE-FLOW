package com.procureflow.auth.service;
import com.procureflow.auth.dto.AuthDtos.*; import com.procureflow.common.exception.BadRequestException; import com.procureflow.common.validation.EnumParser;
import com.procureflow.security.JwtService; import com.procureflow.users.entity.*; import com.procureflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.authentication.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service;
import java.util.Map;
@Service @RequiredArgsConstructor
public class AuthService {
  private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt; private final AuthenticationManager am;
  public AuthResponse register(RegisterRequest req){
    if(users.existsByEmail(req.email())) throw new BadRequestException("Email already exists");
    Role role = EnumParser.parse(Role.class, req.role());
    if(role!=Role.EMPLOYEE) throw new BadRequestException("Self-registration is limited to EMPLOYEE accounts");
    User u=users.save(User.builder().fullName(req.fullName()).email(req.email()).password(encoder.encode(req.password())).role(role).active(true).build());
    String token=jwt.generateToken(u.getEmail(), Map.of("role",u.getRole().name(),"uid",u.getId()));
    return new AuthResponse(token,u.getEmail(),u.getFullName(),u.getRole().name());
  }
  public AuthResponse login(LoginRequest req){
    am.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
    User u=users.findByEmail(req.email()).orElseThrow();
    String token=jwt.generateToken(u.getEmail(), Map.of("role",u.getRole().name(),"uid",u.getId()));
    return new AuthResponse(token,u.getEmail(),u.getFullName(),u.getRole().name());
  }
}
