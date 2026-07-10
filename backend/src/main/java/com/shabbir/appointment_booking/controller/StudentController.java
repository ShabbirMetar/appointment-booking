package com.shabbir.appointment_booking.controller;

import com.shabbir.appointment_booking.dto.ApiResponse;
import com.shabbir.appointment_booking.dto.StudentProfileResponse;
import com.shabbir.appointment_booking.entity.User;
import com.shabbir.appointment_booking.exception.ResourceNotFoundException;
import com.shabbir.appointment_booking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        StudentProfileResponse profile = StudentProfileResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .enrollmentNumber(user.getEnrollmentNumber())
                .department(user.getDepartment())
                .year(user.getYear())
                .phoneNumber(user.getPhoneNumber())
                .build();

        return ResponseEntity.ok(
                ApiResponse.success("Profile fetched successfully", profile)
        );
    }
}
