package com.shabbir.appointment_booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MeetingTypeRequest {
    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "description is required")
    @Size(max = 500, message = "500 words only")
    private String description;

    @NotBlank(message = "duration minutes required")
    @Min(value = 5 ,message = "min 5 min duration")
    @Max(value = 180, message="max 180 min or 3hrs duration")
    private int durationMinutes;
}
