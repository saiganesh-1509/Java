package com.medslot.service;

import com.medslot.dto.request.CreateSlotRequest;
import com.medslot.dto.response.SlotResponse;
import com.medslot.entity.DoctorProfile;
import com.medslot.entity.TimeSlot;
import com.medslot.entity.User;
import com.medslot.enums.Role;
import com.medslot.enums.SlotStatus;
import com.medslot.exception.InvalidActionException;
import com.medslot.repository.DoctorProfileRepository;
import com.medslot.repository.TimeSlotRepository;
import com.medslot.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SlotServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SlotService slotService;

    private User doctorUser;
    private DoctorProfile verifiedDoctor;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        tomorrow = LocalDate.now().plusDays(1);
        doctorUser = User.builder()
                .id(2L)
                .fullName("Dr. Meera Nair")
                .email("meera@example.com")
                .role(Role.DOCTOR)
                .build();

        verifiedDoctor = DoctorProfile.builder()
                .id(10L)
                .user(doctorUser)
                .specialization("Dermatology")
                .consultationFee(BigDecimal.valueOf(600))
                .verified(true)
                .build();
    }

    @Test
    void createSlot_ValidNonOverlapping_ReturnsCreatedSlot() {
        CreateSlotRequest request = new CreateSlotRequest(
                tomorrow,
                LocalTime.of(11, 0),
                LocalTime.of(11, 30)
        );

        when(userRepository.findByEmail("meera@example.com")).thenReturn(Optional.of(doctorUser));
        when(doctorProfileRepository.findByUserId(2L)).thenReturn(Optional.of(verifiedDoctor));
        when(timeSlotRepository.findByDoctorIdOrderBySlotDateAscStartTimeAsc(10L)).thenReturn(List.of());
        when(timeSlotRepository.save(any(TimeSlot.class))).thenAnswer(inv -> {
            TimeSlot slot = inv.getArgument(0);
            slot.setId(201L);
            return slot;
        });

        SlotResponse response = slotService.createSlot("meera@example.com", request);

        assertEquals(201L, response.id());
        assertEquals(SlotStatus.AVAILABLE, response.status());
        assertEquals(LocalTime.of(11, 0), response.startTime());
    }

    @Test
    void createSlot_OverlappingSlot_ThrowsInvalidActionException() {
        TimeSlot existing = TimeSlot.builder()
                .id(200L)
                .doctor(verifiedDoctor)
                .slotDate(tomorrow)
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(11, 0))
                .status(SlotStatus.AVAILABLE)
                .build();

        CreateSlotRequest overlappingRequest = new CreateSlotRequest(
                tomorrow,
                LocalTime.of(10, 30),
                LocalTime.of(11, 30)
        );

        when(userRepository.findByEmail("meera@example.com")).thenReturn(Optional.of(doctorUser));
        when(doctorProfileRepository.findByUserId(2L)).thenReturn(Optional.of(verifiedDoctor));
        when(timeSlotRepository.findByDoctorIdOrderBySlotDateAscStartTimeAsc(10L)).thenReturn(List.of(existing));

        assertThrows(
                InvalidActionException.class,
                () -> slotService.createSlot("meera@example.com", overlappingRequest)
        );
    }
}