package com.medslot.controller;

import com.medslot.dto.response.DoctorProfileResponse;
import com.medslot.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorProfileResponse>> getVerifiedDoctors(
            @RequestParam(required = false) String specialization
    ) {
        return ResponseEntity.ok(doctorService.getVerifiedDoctors(specialization));
    }

    @GetMapping("/admin/doctors")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorProfileResponse>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctorsForAdmin());
    }

    @PatchMapping("/admin/doctors/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DoctorProfileResponse> verifyDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.verifyDoctor(id));
    }
}