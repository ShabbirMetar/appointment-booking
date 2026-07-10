package com.shabbir.appointment_booking.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MeetingTypeRequest {
    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "description is required")
    @Size(max = 500, message = "500 words only")
    private String description;

    @NotNull(message = "duration minutes required")
    @Min(value = 5 ,message = "min 5 min duration")
    @Max(value = 180, message="max 180 min or 3hrs duration")
    private int durationMinutes;
}
