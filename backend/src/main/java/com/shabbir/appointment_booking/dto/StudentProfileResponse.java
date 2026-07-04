package com.shabbir.appointment_booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String enrollmentNumber;
    private String department;
    private String year;
    private String phoneNumber;
}