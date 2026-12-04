package com.medslot.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookingRequest(
        @NotNull(message = "Slot ID is required")
        Long slotId,

        @Size(max = 1000, message = "Notes must be at most 1000 characters")
        String notes
) {}