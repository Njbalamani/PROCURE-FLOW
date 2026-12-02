package com.procureflow.auth;
import com.procureflow.auth.dto.AuthDtos.*; import com.procureflow.auth.service.AuthService; import com.procureflow.common.exception.BadRequestException; import com.procureflow.security.JwtService;
import com.procureflow.users.entity.*; import com.procureflow.users.repository.UserRepository;
import org.junit.jupiter.api.Test; import org.springframework.security.authentication.AuthenticationManager; import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
class AuthServiceTest {
  private final UserRepository users=mock(UserRepository.class); private final JwtService jwt=mock(JwtService.class); private final AuthenticationManager am=mock(AuthenticationManager.class); private final PasswordEncoder pe=mock(PasswordEncoder.class);
  private final AuthService svc=new AuthService(users,pe,jwt,am);
  @Test void loginReturnsToken(){
    User user=User.builder().email("a@b.com").fullName("A").role(Role.EMPLOYEE).password("x").build(); user.setId(1L);
    when(users.findByEmail("a@b.com")).thenReturn(Optional.of(user));
    when(jwt.generateToken(any(), any())).thenReturn("tok");
    var res=svc.login(new LoginRequest("a@b.com","pw"));
    assertEquals("tok", res.token()); assertEquals("EMPLOYEE", res.role());
  }
  @Test void selfRegistrationRejectsPrivilegedRole(){
    assertThrows(BadRequestException.class, () -> svc.register(new RegisterRequest("A","a@b.com","pw","FINANCE_OFFICER")));
    verify(users, never()).save(any());
  }
  @Test void selfRegistrationRejectsUnknownRole(){
    assertThrows(BadRequestException.class, () -> svc.register(new RegisterRequest("A","a@b.com","pw","NOT_A_ROLE")));
    verify(users, never()).save(any());
  }
}
