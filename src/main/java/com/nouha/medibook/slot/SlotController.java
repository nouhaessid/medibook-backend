package com.nouha.medibook.slot;

import com.nouha.medibook.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Slots")
public class SlotController {

    private final SlotService slotService;

    @GetMapping("/doctors/{doctorId}/slots/days")
    @Operation(summary = "Days that have a free slot, for the calendar (public)",
            description = "Maximum range: 62 days.")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Days with at least one free slot")
    @ApiResponse(responseCode = "400", description = "'to' is before 'from', or the range is too long", content = @Content)
    @ApiResponse(responseCode = "404", description = "No doctor with this id", content = @Content)
    public ResponseEntity<List<LocalDate>> getDaysWithFreeSlots(
            @Parameter(example = "1") @PathVariable Integer doctorId,
            @Parameter(example = "2026-12-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(slotService.getDaysWithFreeSlots(doctorId, from, to));
    }

    @GetMapping("/doctors/{doctorId}/slots")
    @Operation(summary = "Free slots of one day, future ones only (public)")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Free slots")
    @ApiResponse(responseCode = "404", description = "No doctor with this id", content = @Content)
    public ResponseEntity<List<SlotResponse>> getFreeSlotsByDate(
            @Parameter(example = "1") @PathVariable Integer doctorId,
            @Parameter(example = "2026-12-20")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(slotService.getFreeSlotsByDate(doctorId, date));
    }

    @PostMapping("/slots")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Create a 30-minute slot (doctor)")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "400", description = "The slot starts in the past", content = @Content)
    @ApiResponse(responseCode = "409", description = "The slot overlaps with an existing slot", content = @Content)
    public ResponseEntity<DoctorSlotResponse> createSlot(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(slotService.createSlot(user, request));
    }

    @DeleteMapping("/slots/{slotId}")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Delete one of my slots (doctor)",
            description = "Its cancelled appointments are deleted with it.")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "Slot not found (or it belongs to another doctor)", content = @Content)
    @ApiResponse(responseCode = "409", description = "The slot has a booked or completed appointment", content = @Content)
    public ResponseEntity<Void> deleteSlot(@AuthenticationPrincipal User user,
                                           @Parameter(example = "1") @PathVariable Integer slotId) {
        slotService.deleteSlot(user, slotId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/slots/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "My slots, free and booked (doctor)",
            description = "appointmentId is null when the slot is free. Maximum range: 62 days.")
    @ApiResponse(responseCode = "200", description = "My slots")
    @ApiResponse(responseCode = "400", description = "'to' is before 'from', or the range is too long", content = @Content)
    public ResponseEntity<List<DoctorSlotResponse>> getMySlots(
            @AuthenticationPrincipal User user,
            @Parameter(example = "2026-12-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(slotService.getMySlots(user, from, to));
    }
}