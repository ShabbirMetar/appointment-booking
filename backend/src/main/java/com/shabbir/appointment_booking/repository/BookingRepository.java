package com.shabbir.appointment_booking.repository;

import com.shabbir.appointment_booking.entity.Booking;
import com.shabbir.appointment_booking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    //student seeing their own booking
    List<Booking> findByUserId(Long userId);

    //admin view all booking by status
    List<Booking> findByStatus(BookingStatus status);

//    student's booking by status
    List<Booking> findByUser_IdAndStatus(Long userId, BookingStatus status);

//    check if the slot is already booked(prevents duplicate)
    boolean existsBySlot_IdAndStatusNot(Long slotId, BookingStatus status);
}
