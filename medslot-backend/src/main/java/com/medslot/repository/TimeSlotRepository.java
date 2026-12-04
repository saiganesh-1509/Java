package com.medslot.repository;

import com.medslot.entity.TimeSlot;
import com.medslot.enums.SlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
    List<TimeSlot> findByDoctorIdAndSlotDateAndStatusOrderByStartTimeAsc(
            Long doctorId,
            LocalDate slotDate,
            SlotStatus status
    );

    List<TimeSlot> findByDoctorIdOrderBySlotDateAscStartTimeAsc(Long doctorId);
}