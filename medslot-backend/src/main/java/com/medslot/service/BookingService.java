package com.medslot.service;

import com.medslot.dto.response.AppointmentResponse;
import com.medslot.entity.Appointment;
import com.medslot.entity.DoctorProfile;
import com.medslot.entity.TimeSlot;
import com.medslot.entity.User;
import com.medslot.enums.AppointmentStatus;
import com.medslot.enums.SlotStatus;
import com.medslot.exception.InvalidActionException;
import com.medslot.exception.ResourceNotFoundException;
import com.medslot.exception.SlotUnavailableException;
import com.medslot.repository.AppointmentRepository;
import com.medslot.repository.DoctorProfileRepository;
import com.medslot.repository.TimeSlotRepository;
import com.medslot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TimeSlotRepository timeSlotRepository;
    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public AppointmentResponse bookSlot(Long slotId, String patientEmail, String notes) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Patient account not found"));

        TimeSlot slot = timeSlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Time slot not found with id: " + slotId));

        if (!slot.getDoctor().isVerified()) {
            throw new InvalidActionException("Cannot book slots for an unverified doctor");
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotUnavailableException("Selected time slot is no longer available");
        }

        try {
            slot.setStatus(SlotStatus.BOOKED);
            timeSlotRepository.saveAndFlush(slot);

            Appointment appointment = Appointment.builder()
                    .slot(slot)
                    .patient(patient)
                    .status(AppointmentStatus.CONFIRMED)
                    .notes(notes)
                    .build();

            return toResponse(appointmentRepository.save(appointment));
        } catch (ObjectOptimisticLockingFailureException ex) {
            throw new SlotUnavailableException("Another user just booked this slot. Please select another slot.");
        }
    }

    @Transactional
    public AppointmentResponse cancelAppointment(Long appointmentId, String requesterEmail) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        boolean isPatient = appointment.getPatient().getEmail().equalsIgnoreCase(requesterEmail);
        boolean isDoctor = appointment.getSlot().getDoctor().getUser().getEmail().equalsIgnoreCase(requesterEmail);

        if (!isPatient && !isDoctor) {
            throw new InvalidActionException("You are not authorized to cancel this appointment");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidActionException("Appointment is already cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new InvalidActionException("Completed appointments cannot be cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        TimeSlot slot = appointment.getSlot();
        slot.setStatus(SlotStatus.AVAILABLE);

        timeSlotRepository.save(slot);
        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse completeAppointment(Long appointmentId, String doctorEmail, String notes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        String assignedDoctorEmail = appointment.getSlot().getDoctor().getUser().getEmail();
        if (!assignedDoctorEmail.equalsIgnoreCase(doctorEmail)) {
            throw new InvalidActionException("Only the assigned doctor can complete this appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new InvalidActionException("Only confirmed appointments can be marked completed");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        if (notes != null && !notes.isBlank()) {
            appointment.setNotes(notes.trim());
        }

        return toResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getPatientAppointments(String patientEmail) {
        User patient = userRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Patient account not found"));

        return appointmentRepository.findByPatientIdOrderByBookedAtDesc(patient.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> getDoctorAppointments(String doctorEmail) {
        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor account not found"));

        DoctorProfile doctor = doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        return appointmentRepository.findBySlotDoctorIdOrderByBookedAtDesc(doctor.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AppointmentResponse toResponse(Appointment appointment) {
        TimeSlot slot = appointment.getSlot();
        DoctorProfile doctor = slot.getDoctor();
        return new AppointmentResponse(
                appointment.getId(),
                slot.getId(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                doctor.getUser().getFullName(),
                doctor.getSpecialization(),
                appointment.getStatus(),
                appointment.getNotes(),
                appointment.getBookedAt()
        );
    }
}