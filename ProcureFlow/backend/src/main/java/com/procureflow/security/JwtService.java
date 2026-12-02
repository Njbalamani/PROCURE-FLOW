package com.procureflow.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.util.*; import java.util.Date;
@Service
public class JwtService {
  private final SecretKey key; private final long expirationMs;
  public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms:86400000}") long expirationMs){
    this.key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expirationMs=expirationMs;
  }
  public String generateToken(String subject, Map<String,Object> claims){ Date now=new Date(); Date exp=new Date(now.getTime()+expirationMs);
    return Jwts.builder().subject(subject).claims(claims).issuedAt(now).expiration(exp).signWith(key).compact(); }
  public String extractSubject(String token){ return parse(token).getPayload().getSubject(); }
  public boolean isValid(String token){ try{ parse(token); return true; } catch(Exception e){ return false; } }
  private Jws<Claims> parse(String token){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(token); }
}
