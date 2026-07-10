package com.shabbir.appointment_booking.dto;

import com.shabbir.appointment_booking.enums.OtpType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResendOtpRequest {
    @NotBlank(message = "email is required")
    private String email;

    @NotNull(message = "otp type is required")
    private OtpType type;
}
