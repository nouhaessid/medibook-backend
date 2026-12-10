package com.nouha.medibook.slot;

import com.nouha.medibook.user.User;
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
public class SlotController {


    private final SlotService slotService;

    //Days that have at least one free slot(calendar). Max range 62 days.
    @GetMapping("/doctors/{doctorId}/slots/days")
    public ResponseEntity<List<LocalDate>> getDaysWithFreeSlots(
            @PathVariable Integer doctorId,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to
    ) {
        return ResponseEntity.ok(slotService.getDaysWithFreeSlots(doctorId, from, to));
    }

    //Free slots of one day (future ones only).
    @GetMapping("/doctors/{doctorId}/slots")
    public ResponseEntity<List<SlotResponse>> getFreeSlotsByDate(
            @PathVariable Integer doctorId,
            @RequestParam LocalDate date
    ){
        return ResponseEntity.ok(slotService.getFreeSlotsByDate(doctorId, date));
    }

    @PostMapping("/slots")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DoctorSlotResponse> createSlot(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateSlotRequest request
    ){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(slotService.createSlot(user, request));
    }

    @DeleteMapping("/slots/{slotId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> deleteSlot(@AuthenticationPrincipal User user,
                                           @PathVariable Integer slotId) {
        slotService.deleteSlot(user, slotId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/slots/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<DoctorSlotResponse>> getMySlots(
            @AuthenticationPrincipal User user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(slotService.getMySlots(user, from, to));
    }
}
