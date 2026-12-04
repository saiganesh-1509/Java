package com.medslot.service;

import com.medslot.dto.response.AppointmentResponse;
import com.medslot.entity.Appointment;
import com.medslot.entity.DoctorProfile;
import com.medslot.entity.TimeSlot;
import com.medslot.entity.User;
import com.medslot.enums.AppointmentStatus;
import com.medslot.enums.Role;
import com.medslot.enums.SlotStatus;
import com.medslot.exception.InvalidActionException;
import com.medslot.exception.SlotUnavailableException;
import com.medslot.repository.AppointmentRepository;
import com.medslot.repository.DoctorProfileRepository;
import com.medslot.repository.TimeSlotRepository;
import com.medslot.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DoctorProfileRepository doctorProfileRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private BookingService bookingService;

    private User patient;
    private User doctorUser;
    private DoctorProfile doctorProfile;
    private TimeSlot availableSlot;

    @BeforeEach
    void setUp() {
        patient = User.builder()
                .id(1L)
                .fullName("Aarav Sharma")
                .email("aarav@example.com")
                .role(Role.PATIENT)
                .build();

        doctorUser = User.builder()
                .id(2L)
                .fullName("Dr. Meera Nair")
                .email("meera@example.com")
                .role(Role.DOCTOR)
                .build();

        doctorProfile = DoctorProfile.builder()
                .id(10L)
                .user(doctorUser)
                .specialization("Cardiology")
                .consultationFee(BigDecimal.valueOf(800))
                .verified(true)
                .build();

        availableSlot = TimeSlot.builder()
                .id(100L)
                .doctor(doctorProfile)
                .slotDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(10, 0))
                .endTime(LocalTime.of(10, 30))
                .status(SlotStatus.AVAILABLE)
                .version(0L)
                .build();
    }

    @Test
    void bookSlot_Success_MarksSlotBookedAndCreatesConfirmedAppointment() {
        when(userRepository.findByEmail("aarav@example.com")).thenReturn(Optional.of(patient));
        when(timeSlotRepository.findById(100L)).thenReturn(Optional.of(availableSlot));
        when(timeSlotRepository.saveAndFlush(any(TimeSlot.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> {
            Appointment appt = inv.getArgument(0);
            appt.setId(500L);
            return appt;
        });

        AppointmentResponse response = bookingService.bookSlot(100L, "aarav@example.com", "Chest checkup");

        assertEquals(500L, response.id());
        assertEquals(SlotStatus.BOOKED, availableSlot.getStatus());
        assertEquals(AppointmentStatus.CONFIRMED, response.status());
        assertEquals("Chest checkup", response.notes());
        verify(timeSlotRepository).saveAndFlush(availableSlot);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void bookSlot_OptimisticLockConflict_ThrowsSlotUnavailableException() {
        when(userRepository.findByEmail("aarav@example.com")).thenReturn(Optional.of(patient));
        when(timeSlotRepository.findById(100L)).thenReturn(Optional.of(availableSlot));
        when(timeSlotRepository.saveAndFlush(any(TimeSlot.class)))
                .thenThrow(new ObjectOptimisticLockingFailureException(TimeSlot.class, 100L));

        assertThrows(
                SlotUnavailableException.class,
                () -> bookingService.bookSlot(100L, "aarav@example.com", null)
        );
    }

    @Test
    void cancelAppointment_ByPatient_CancelsAppointmentAndReleasesSlot() {
        availableSlot.setStatus(SlotStatus.BOOKED);
        Appointment appointment = Appointment.builder()
                .id(500L)
                .slot(availableSlot)
                .patient(patient)
                .status(AppointmentStatus.CONFIRMED)
                .build();

        when(appointmentRepository.findById(500L)).thenReturn(Optional.of(appointment));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenAnswer(inv -> inv.getArgument(0));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        AppointmentResponse response = bookingService.cancelAppointment(500L, "aarav@example.com");

        assertEquals(AppointmentStatus.CANCELLED, response.status());
        assertEquals(SlotStatus.AVAILABLE, availableSlot.getStatus());
    }

    @Test
    void bookSlot_UnverifiedDoctor_ThrowsInvalidActionException() {
        doctorProfile.setVerified(false);
        when(userRepository.findByEmail("aarav@example.com")).thenReturn(Optional.of(patient));
        when(timeSlotRepository.findById(100L)).thenReturn(Optional.of(availableSlot));

        assertThrows(
                InvalidActionException.class,
                () -> bookingService.bookSlot(100L, "aarav@example.com", null)
        );
    }
}