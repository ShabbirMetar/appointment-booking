package com.shabbir.appointment_booking.service;

import com.shabbir.appointment_booking.dto.BookingRequest;
import com.shabbir.appointment_booking.dto.BookingResponse;
import com.shabbir.appointment_booking.entity.Booking;
import com.shabbir.appointment_booking.entity.Slot;
import com.shabbir.appointment_booking.entity.User;
import com.shabbir.appointment_booking.enums.BookingStatus;
import com.shabbir.appointment_booking.exception.*;
import com.shabbir.appointment_booking.repository.BookingRepository;
import com.shabbir.appointment_booking.repository.SlotRepository;
import com.shabbir.appointment_booking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    // ─── BOOK A SLOT ─────────────────────────────────────────────

    @Transactional
    public BookingResponse bookSlot(BookingRequest request, String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Slot slot = slotRepository.findById(request.getSlotId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Slot not found with id: " + request.getSlotId()
                        )
                );

        // check availability
        if (!slot.isAvailable()) {
            throw new SlotNotAvailableException(
                    "This slot is no longer available"
            );
        }

        // check double booking via repository
        if (bookingRepository.existsBySlot_IdAndStatusNot(
                slot.getId(), BookingStatus.CANCELLED)) {
            throw new SlotNotAvailableException(
                    "This slot has already been booked"
            );
        }

        // mark slot unavailable — optimistic lock protects this
        slot.setAvailable(false);
        slotRepository.save(slot);

        // create booking
        Booking booking = Booking.builder()
                .user(student)
                .slot(slot)
                .status(BookingStatus.PENDING)
                .build();

        Booking saved = bookingRepository.save(booking);

        // send confirmation email
        emailService.sendBookingConfirmationEmail(
                student.getEmail(),
                student.getName(),
                slot.getService().getName(),
                slot.getDate().toString(),
                slot.getStartTime().toString()
        );

        return mapToBookingResponse(saved);
    }

    // ─── STUDENT — VIEW MY BOOKINGS ──────────────────────────────
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String email) {
        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return bookingRepository.findByUserId(student.getId())
                .stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    // ─── STUDENT — CANCEL MY BOOKING ─────────────────────────────

    @Transactional
    public BookingResponse cancelMyBooking(Long bookingId, String email) {
        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId
                        )
                );

        // make sure student owns this booking
        if (!booking.getUser().getId().equals(student.getId())) {
            throw new UnauthorizedAccessException(
                    "You are not authorized to cancel this booking"
            );
        }

        // can't cancel already cancelled
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new SlotNotAvailableException(
                    "Booking is already cancelled"
            );
        }

        // cancel and reopen slot
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        booking.getSlot().setAvailable(true);
        slotRepository.save(booking.getSlot());

        return mapToBookingResponse(booking);
    }

    // ─── ADMIN — VIEW ALL BOOKINGS ────────────────────────────────
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::mapToBookingResponse)
                .collect(Collectors.toList());
    }

    // ─── ADMIN — APPROVE BOOKING ──────────────────────────────────

    @Transactional
    public BookingResponse approveBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId
                        )
                );

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new SlotNotAvailableException(
                    "Only pending bookings can be approved"
            );
        }

        booking.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(booking);

        // notify student
        emailService.sendBookingStatusEmail(
                booking.getUser().getEmail(),
                booking.getUser().getName(),
                booking.getSlot().getService().getName(),
                booking.getSlot().getDate().toString(),
                booking.getSlot().getStartTime().toString(),
                "APPROVED"
        );

        return mapToBookingResponse(booking);
    }

    // ─── ADMIN — CANCEL BOOKING ───────────────────────────────────

    @Transactional
    public BookingResponse adminCancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id: " + bookingId
                        )
                );

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new SlotNotAvailableException(
                    "Booking is already cancelled"
            );
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        // reopen slot
        booking.getSlot().setAvailable(true);
        slotRepository.save(booking.getSlot());

        // notify student
        emailService.sendBookingStatusEmail(
                booking.getUser().getEmail(),
                booking.getUser().getName(),
                booking.getSlot().getService().getName(),
                booking.getSlot().getDate().toString(),
                booking.getSlot().getStartTime().toString(),
                "CANCELLED"
        );

        return mapToBookingResponse(booking);
    }

    // ─── MAPPER ──────────────────────────────────────────────────

    private BookingResponse mapToBookingResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .studentName(booking.getUser().getName())
                .enrollmentNumber(booking.getUser().getEnrollmentNumber())
                .meetingTypeName(booking.getSlot().getService().getName())
                .date(booking.getSlot().getDate())
                .startTime(booking.getSlot().getStartTime())
                .endTime(booking.getSlot().getEndTime())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
