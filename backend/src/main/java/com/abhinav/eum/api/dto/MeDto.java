package com.abhinav.eum.api.dto;

import com.abhinav.eum.domain.RoleName;

import java.util.Set;

public record MeDto(String email, String fullName, Set<RoleName> roles) {}
