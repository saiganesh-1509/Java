package com.medslot.service;

import com.medslot.dto.request.CreateSlotRequest;
import com.medslot.dto.response.SlotResponse;
import com.medslot.entity.DoctorProfile;
import com.medslot.entity.TimeSlot;
import com.medslot.entity.User;
import com.medslot.enums.SlotStatus;
import com.medslot.exception.InvalidActionException;
import com.medslot.exception.ResourceNotFoundException;
import com.medslot.repository.DoctorProfileRepository;
import com.medslot.repository.TimeSlotRepository;
import com.medslot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final UserRepository userRepository;

    @Transactional
    public SlotResponse createSlot(String doctorEmail, CreateSlotRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new InvalidActionException("End time must be after start time");
        }

        User user = userRepository.findByEmail(doctorEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor user not found"));

        DoctorProfile doctor = doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found"));

        if (!doctor.isVerified()) {
            throw new InvalidActionException("Doctor profile must be verified by an admin before creating slots");
        }

        List<TimeSlot> existingSlots = timeSlotRepository.findByDoctorIdOrderBySlotDateAscStartTimeAsc(doctor.getId());
        boolean overlaps = existingSlots.stream()
                .filter(s -> s.getSlotDate().equals(request.slotDate()))
                .filter(s -> s.getStatus() != SlotStatus.BLOCKED)
                .anyMatch(s -> request.startTime().isBefore(s.getEndTime()) && request.endTime().isAfter(s.getStartTime()));

        if (overlaps) {
            throw new InvalidActionException("Slot overlaps with an existing slot on " + request.slotDate());
        }

        TimeSlot slot = TimeSlot.builder()
                .doctor(doctor)
                .slotDate(request.slotDate())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .status(SlotStatus.AVAILABLE)
                .build();

        return toResponse(timeSlotRepository.save(slot));
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        if (!doctorProfileRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with id: " + doctorId);
        }

        return timeSlotRepository
                .findByDoctorIdAndSlotDateAndStatusOrderByStartTimeAsc(doctorId, date, SlotStatus.AVAILABLE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public SlotResponse toResponse(TimeSlot slot) {
        DoctorProfile doctor = slot.getDoctor();
        return new SlotResponse(
                slot.getId(),
                doctor.getId(),
                doctor.getUser().getFullName(),
                doctor.getSpecialization(),
                slot.getSlotDate(),
                slot.getStartTime(),
                slot.getEndTime(),
                slot.getStatus()
        );
    }
}