package com.shabbir.appointment_booking.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Pattern(
//            regexp = "^[a-zA-Z0-9._%+-]+@sot\\.pdpu\\.ac\\.in$",
//            message="only @sot.pdpu.ac.in domain email are allowed"
            regexp = "^[a-zA-Z0-9._%+-]+@gmail\\.com$",
            message="gmail domain are allowed"
    )
    private String email;

    @NotBlank(message = "password is required")
    @Size(min = 8,message="password must be at least 8 character")
    private String password;

    @NotBlank(message="enrollment number is required")
    private String enrollmentNumber;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "year is required")
    private String year;
    @NotBlank(message = "phone number is required")
    @Pattern(
            regexp = "^[6-9]\\d{9}$",
            message = "Enter a valid 10 digit Indian phone number"
    )
    private String phoneNumber;
}
