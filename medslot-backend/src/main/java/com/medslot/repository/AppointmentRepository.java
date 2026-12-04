package com.medslot.repository;

import com.medslot.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByPatientIdOrderByBookedAtDesc(Long patientId);
    List<Appointment> findBySlotDoctorIdOrderByBookedAtDesc(Long doctorId);
}