package com.medslot.dto.response;

import com.medslot.enums.SlotStatus;

import java.time.LocalDate;
import java.time.LocalTime;

public record SlotResponse(
        Long id,
        Long doctorId,
        String doctorName,
        String specialization,
        LocalDate slotDate,
        LocalTime startTime,
        LocalTime endTime,
        SlotStatus status
) {}