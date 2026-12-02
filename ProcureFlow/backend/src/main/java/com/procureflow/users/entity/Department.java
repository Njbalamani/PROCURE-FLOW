package com.procureflow.users.entity;
import com.procureflow.common.entity.BaseEntity; import jakarta.persistence.*; import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity @Table(name="departments")
public class Department extends BaseEntity { @Column(nullable=false, unique=true) private String name; private String description; }
