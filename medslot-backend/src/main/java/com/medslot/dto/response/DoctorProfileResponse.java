package com.medslot.dto.response;

import java.math.BigDecimal;

public record DoctorProfileResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String specialization,
        BigDecimal consultationFee,
        String bio,
        boolean verified
) {}