package com.shabbir.appointment_booking.dto;

import lombok.*;
import lombok.Data;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingTypeResponse {
    private Long id;
    private String name;
    private String description;
    private int durationMinutes;
}
