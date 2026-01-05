package com.abhinav.eum.service;

import com.abhinav.eum.domain.AuditAction;
import com.abhinav.eum.domain.AuditLog;
import com.abhinav.eum.repo.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

  private final AuditLogRepository repo;

  public AuditService(AuditLogRepository repo) {
    this.repo = repo;
  }

  public void log(AuditAction action, String actorEmail, String targetEmail, String message, String ip, String userAgent) {
    repo.save(AuditLog.builder()
        .action(action)
        .actorEmail(actorEmail == null ? "anonymous" : actorEmail)
        .targetEmail(targetEmail)
        .message(message)
        .ip(ip)
        .userAgent(userAgent)
        .build());
  }

  public Page<AuditLog> search(String q, Pageable pageable) {
    if (q == null || q.isBlank()) return repo.findAll(pageable);
    return repo.findByActorEmailContainingIgnoreCaseOrTargetEmailContainingIgnoreCaseOrMessageContainingIgnoreCase(q, q, q, pageable);
  }
}
