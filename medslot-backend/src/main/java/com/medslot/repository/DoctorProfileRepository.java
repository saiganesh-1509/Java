package com.medslot.repository;

import com.medslot.entity.DoctorProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, Long> {
    Optional<DoctorProfile> findByUserId(Long userId);
    List<DoctorProfile> findByVerifiedTrue();
    List<DoctorProfile> findByVerifiedTrueAndSpecializationIgnoreCase(String specialization);
}