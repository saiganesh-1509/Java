package com.medslot.controller;

import com.medslot.dto.request.CreateSlotRequest;
import com.medslot.dto.response.SlotResponse;
import com.medslot.service.SlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @PostMapping("/slots")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<SlotResponse> createSlot(
            Principal principal,
            @Valid @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(slotService.createSlot(principal.getName(), request));
    }

    @GetMapping("/doctors/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(slotService.getAvailableSlots(doctorId, date));
    }
}