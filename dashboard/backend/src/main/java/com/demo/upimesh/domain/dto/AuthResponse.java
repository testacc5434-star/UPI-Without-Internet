package com.demo.upimesh.domain.dto;

import com.demo.upimesh.domain.enums.UserRole;

public record AuthResponse(String token, String vpa, String holderName, UserRole role) {}
