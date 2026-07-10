package com.shabbir.appointment_booking.controller;

import com.shabbir.appointment_booking.dto.*;
import com.shabbir.appointment_booking.service.MeetingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MeetingController {

    @Autowired
    private MeetingService meetingService;

    // ─── MEETING TYPES ───────────────────────────────────────────

    // public — both roles can view
    @GetMapping("/meeting-types")
    public ResponseEntity<ApiResponse<List<MeetingTypeResponse>>> getAllMeetingTypes() {
        List<MeetingTypeResponse> types = meetingService.getAllMeetingTypes();
        return ResponseEntity.ok(
                ApiResponse.success("Meeting types fetched successfully", types)
        );
    }

    // admin only
    @PostMapping("/admin/meeting-types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MeetingTypeResponse>> createMeetingType(
            @Valid @RequestBody MeetingTypeRequest request) {
        MeetingTypeResponse response = meetingService.createMeetingType(request);
        return ResponseEntity.ok(
                ApiResponse.success("Meeting type created successfully", response)
        );
    }

    @PutMapping("/admin/meeting-types/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<MeetingTypeResponse>> updateMeetingType(
            @PathVariable Long id,
            @Valid @RequestBody MeetingTypeRequest request) {
        MeetingTypeResponse response = meetingService.updateMeetingType(id, request);
        return ResponseEntity.ok(
                ApiResponse.success("Meeting type updated successfully", response)
        );
    }

    @DeleteMapping("/admin/meeting-types/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMeetingType(
            @PathVariable Long id) {
        meetingService.deleteMeetingType(id);
        return ResponseEntity.ok(
                ApiResponse.success("Meeting type deleted successfully")
        );
    }

    // ─── SLOTS ───────────────────────────────────────────────────

    // public — students browse available slots
    @GetMapping("/slots")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAvailableSlots(
            @RequestParam Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<SlotResponse> slots = meetingService.getAvailableSlots(serviceId, date);
        return ResponseEntity.ok(
                ApiResponse.success("Available slots fetched successfully", slots)
        );
    }

    // admin — view all slots including unavailable
    @GetMapping("/admin/slots")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<SlotResponse>>> getAllSlots(
            @RequestParam Long serviceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<SlotResponse> slots = meetingService.getAllSlots(serviceId, date);
        return ResponseEntity.ok(
                ApiResponse.success("Slots fetched successfully", slots)
        );
    }

    @PostMapping("/admin/slots")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SlotResponse>> createSlot(
            @Valid @RequestBody SlotRequest request) {
        SlotResponse response = meetingService.createSlot(request);
        return ResponseEntity.ok(
                ApiResponse.success("Slot created successfully", response)
        );
    }

    @DeleteMapping("/admin/slots/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteSlot(@PathVariable Long id) {
        meetingService.deleteSlot(id);
        return ResponseEntity.ok(
                ApiResponse.success("Slot deleted successfully")
        );
    }
}