package com.shabbir.appointment_booking.service;

import com.shabbir.appointment_booking.dto.MeetingTypeRequest;
import com.shabbir.appointment_booking.dto.MeetingTypeResponse;
import com.shabbir.appointment_booking.dto.SlotRequest;
import com.shabbir.appointment_booking.dto.SlotResponse;
import com.shabbir.appointment_booking.entity.AppService;
import com.shabbir.appointment_booking.entity.Slot;
import com.shabbir.appointment_booking.exception.DuplicateResourceException;
import com.shabbir.appointment_booking.exception.ResourceNotFoundException;
import com.shabbir.appointment_booking.repository.AppServiceRepository;
import com.shabbir.appointment_booking.repository.SlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MeetingService {

    @Autowired
    private AppServiceRepository appServiceRepository;

    @Autowired
    private SlotRepository slotRepository;

    // ─── MEETING TYPES ───────────────────────────────────────────

    public MeetingTypeResponse createMeetingType(MeetingTypeRequest request) {
        if (appServiceRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException(
                    "Meeting type already exists: " + request.getName()
            );
        }

        AppService service = AppService.builder()
                .name(request.getName())
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .build();

        AppService saved = appServiceRepository.save(service);
        return mapToMeetingTypeResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MeetingTypeResponse> getAllMeetingTypes() {
        return appServiceRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToMeetingTypeResponse)
                .collect(Collectors.toList());
    }


    public MeetingTypeResponse updateMeetingType(Long id, MeetingTypeRequest request) {
        AppService service = appServiceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meeting type not found with id: " + id
                        )
                );

        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setDurationMinutes(request.getDurationMinutes());

        AppService updated = appServiceRepository.save(service);
        return mapToMeetingTypeResponse(updated);
    }

    public void deleteMeetingType(Long id) {
        if (!appServiceRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Meeting type not found with id: " + id
            );
        }
        appServiceRepository.deleteById(id);
    }

    // ─── SLOTS ───────────────────────────────────────────────────

    @Transactional
    public SlotResponse createSlot(SlotRequest request) {
        AppService service = appServiceRepository.findById(request.getServiceId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Meeting type not found with id: " + request.getServiceId()
                        )
                );

        // prevent duplicate slot
        if (slotRepository.existsByService_IdAndDateAndStartTime(
                request.getServiceId(), request.getDate(), request.getStartTime())) {
            throw new DuplicateResourceException(
                    "A slot already exists for this meeting type at this date and time"
            );
        }

        Slot slot = Slot.builder()
                .service(service)
                .date(request.getDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .isAvailable(true)
                .build();

        Slot saved = slotRepository.save(slot);
        return mapToSlotResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAvailableSlots(Long serviceId, LocalDate date) {
        return slotRepository
                .findByService_IdAndDateAndIsAvailableTrue(serviceId, date)
                .stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SlotResponse> getAllSlots(Long serviceId, LocalDate date) {
        return slotRepository.findByService_IdAndDate(serviceId, date)
                .stream()
                .map(this::mapToSlotResponse)
                .collect(Collectors.toList());
    }

    public void deleteSlot(Long id) {
        if (!slotRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Slot not found with id: " + id
            );
        }
        slotRepository.deleteById(id);
    }

    // ─── MAPPERS ─────────────────────────────────────────────────

    private MeetingTypeResponse mapToMeetingTypeResponse(AppService service) {
        return MeetingTypeResponse.builder()
                .id(service.getId())
                .name(service.getName())
                .description(service.getDescription())
                .durationMinutes(service.getDurationMinutes())
                .build();
    }

    private SlotResponse mapToSlotResponse(Slot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .meetingTypeName(slot.getService().getName())
                .date(slot.getDate())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .available(slot.isAvailable())
                .build();
    }
}