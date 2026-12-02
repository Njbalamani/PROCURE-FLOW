package com.procureflow.security;
import com.procureflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*; import org.springframework.stereotype.Service;
import java.util.List;
@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
  private final UserRepository users;
  @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var u=users.findByEmail(username).orElseThrow(()->new UsernameNotFoundException("User not found"));
    return new org.springframework.security.core.userdetails.User(u.getEmail(), u.getPassword(), u.isActive(), true, true, true, List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name())));
  }
}
