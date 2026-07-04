package com.shabbir.appointment_booking.repository;

import com.shabbir.appointment_booking.entity.Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface SlotRepository extends JpaRepository<Slot, Long> {

//find all available services and store them in a list
    List<Slot> findByService_IdAndDateAndIsAvailableTrue(Long serviceId, LocalDate date);

// find all the slots(available or not available doesn't matter)(for Admin)
    List<Slot> findByService_IdAndDate(Long serviceId, LocalDate date);

//    check if the slot already exist at the same time(Duplicate prevention)
    boolean existsByService_IdAndDateAndStartTime(Long serviceId, LocalDate date, LocalTime startTime);
}
