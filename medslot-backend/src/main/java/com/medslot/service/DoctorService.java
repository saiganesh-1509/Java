package com.medslot.service;

import com.medslot.dto.response.DoctorProfileResponse;
import com.medslot.entity.DoctorProfile;
import com.medslot.exception.ResourceNotFoundException;
import com.medslot.repository.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;

    @Transactional(readOnly = true)
    public List<DoctorProfileResponse> getVerifiedDoctors(String specialization) {
        List<DoctorProfile> doctors = (specialization == null || specialization.isBlank())
                ? doctorProfileRepository.findByVerifiedTrue()
                : doctorProfileRepository.findByVerifiedTrueAndSpecializationIgnoreCase(specialization.trim());

        return doctors.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DoctorProfileResponse> getAllDoctorsForAdmin() {
        return doctorProfileRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public DoctorProfileResponse verifyDoctor(Long doctorProfileId) {
        DoctorProfile profile = doctorProfileRepository.findById(doctorProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found with id: " + doctorProfileId));
        profile.setVerified(true);
        return toResponse(doctorProfileRepository.save(profile));
    }

    public DoctorProfileResponse toResponse(DoctorProfile profile) {
        return new DoctorProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getFullName(),
                profile.getUser().getEmail(),
                profile.getSpecialization(),
                profile.getConsultationFee(),
                profile.getBio(),
                profile.isVerified()
        );
    }
}