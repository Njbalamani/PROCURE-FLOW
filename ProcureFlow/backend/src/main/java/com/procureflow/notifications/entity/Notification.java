package com.procureflow.notifications.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="notifications")
public class Notification extends BaseEntity {
  @Column(nullable=false) private String recipientEmail;
  @Column(nullable=false) private String title;
  @Column(nullable=false, length=1000) private String message;
  @Column(nullable=false) private boolean readFlag=false;
  @Column(nullable=false) private String type;
}
