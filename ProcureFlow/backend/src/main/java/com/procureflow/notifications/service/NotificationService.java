package com.procureflow.notifications.service;
import com.procureflow.notifications.entity.Notification; import com.procureflow.notifications.repository.NotificationRepository; import com.procureflow.users.repository.UserRepository;
import lombok.RequiredArgsConstructor; import org.springframework.beans.factory.annotation.Value; import org.springframework.mail.SimpleMailMessage; import org.springframework.mail.javamail.JavaMailSender; import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class NotificationService {
  private final NotificationRepository repo; private final UserRepository users; private final JavaMailSender mailSender;
  @Value("${app.mail.from:noreply@procureflow.local}") private String from;
  public void notifyUser(String email,String title,String message){
    repo.save(Notification.builder().recipientEmail(email).title(title).message(message).readFlag(false).type("IN_APP").build());
    try { SimpleMailMessage m=new SimpleMailMessage(); m.setFrom(from); m.setTo(email); m.setSubject(title); m.setText(message); mailSender.send(m); } catch(Exception ignored){}
  }
  public void notifyRole(String role,String title,String message){ users.findAll().stream().filter(u->u.getRole().name().equals(role)).forEach(u->notifyUser(u.getEmail(),title,message)); }
}
