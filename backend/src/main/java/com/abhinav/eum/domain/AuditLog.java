package com.abhinav.eum.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_at", columnList = "createdAt"),
    @Index(name = "idx_audit_actor", columnList = "actorEmail"),
    @Index(name = "idx_audit_action", columnList = "action")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 40)
  private AuditAction action;

  @Column(nullable = false, length = 190)
  private String actorEmail;

  @Column(length = 190)
  private String targetEmail;

  @Column(length = 500)
  private String message;

  @Column(nullable = false)
  private Instant createdAt = Instant.now();

  @Column(length = 80)
  private String ip;

  @Column(length = 200)
  private String userAgent;
}
