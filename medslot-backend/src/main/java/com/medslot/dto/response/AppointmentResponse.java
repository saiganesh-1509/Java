package com.medslot.dto.response;

import com.medslot.enums.AppointmentStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentResponse(
        Long id,
        Long slotId,
        LocalDate slotDate,
        LocalTime startTime,
        LocalTime endTime,
        Long patientId,
        String patientName,
        String doctorName,
        String specialization,
        AppointmentStatus status,
        String notes,
        Instant bookedAt
) {}