package com.abhinav.eum.api.dto;

import com.abhinav.eum.domain.AuditAction;

import java.time.Instant;

public record AuditDto(
    Long id,
    AuditAction action,
    String actorEmail,
    String targetEmail,
    String message,
    Instant createdAt
) {}
