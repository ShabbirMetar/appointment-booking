package com.shabbir.appointment_booking.controller;

import com.shabbir.appointment_booking.dto.ApiResponse;
import com.shabbir.appointment_booking.dto.BookingRequest;
import com.shabbir.appointment_booking.dto.BookingResponse;
import com.shabbir.appointment_booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // ─── STUDENT ENDPOINTS ───────────────────────────────────────

    @PostMapping("/student/bookings")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<BookingResponse>> bookSlot(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse response = bookingService.bookSlot(
                request, userDetails.getUsername()
        );
        return ResponseEntity.ok(
                ApiResponse.success("Meeting request submitted successfully", response)
        );
    }

    @GetMapping("/student/bookings")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<BookingResponse> bookings = bookingService.getMyBookings(
                userDetails.getUsername()
        );
        return ResponseEntity.ok(
                ApiResponse.success("Bookings fetched successfully", bookings)
        );
    }

    @PutMapping("/student/bookings/{id}/cancel")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelMyBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        BookingResponse response = bookingService.cancelMyBooking(
                id, userDetails.getUsername()
        );
        return ResponseEntity.ok(
                ApiResponse.success("Booking cancelled successfully", response)
        );
    }

    // ─── ADMIN ENDPOINTS ─────────────────────────────────────────

    @GetMapping("/admin/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {
        List<BookingResponse> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(
                ApiResponse.success("All bookings fetched successfully", bookings)
        );
    }

    @PutMapping("/admin/bookings/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BookingResponse>> approveBooking(
            @PathVariable Long id) {
        BookingResponse response = bookingService.approveBooking(id);
        return ResponseEntity.ok(
                ApiResponse.success("Booking approved successfully", response)
        );
    }

    @PutMapping("/admin/bookings/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BookingResponse>> adminCancelBooking(
            @PathVariable Long id) {
        BookingResponse response = bookingService.adminCancelBooking(id);
        return ResponseEntity.ok(
                ApiResponse.success("Booking cancelled successfully", response)
        );
    }
}