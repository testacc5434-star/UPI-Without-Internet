package com.demo.upimesh.domain.dto;

import com.demo.upimesh.domain.enums.MeshIndicatorStatus;

public record MeshAvailabilityResponse(
        MeshIndicatorStatus status,
        int nearbyDevices,
        boolean meshBankPayEnabled,
        String message
) {}
