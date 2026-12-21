package com.nouha.medibook.appointment;

import com.nouha.medibook.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('PATIENT')")
    @Operation(summary = "Book a slot (patient)")
    @ApiResponse(responseCode = "201", description = "Booked")
    @ApiResponse(responseCode = "400", description = "The slot is in the past", content = @Content)
    @ApiResponse(responseCode = "404", description = "No slot with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "The slot is already booked", content = @Content)
    public ResponseEntity<AppointmentResponse> book(
            @AuthenticationPrincipal User patient,
            @Valid @RequestBody BookRequest request
    ) {
        AppointmentResponse created =
                appointmentService.book(patient, request.slotId());

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('PATIENT', 'DOCTOR')")
    @Operation(summary = "My appointments (patient or doctor)",
            description = "A patient sees the appointments they booked. A doctor sees the appointments on their slots. Newest first.")
    public ResponseEntity<Page<AppointmentResponse>> getMyAppointments(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return ResponseEntity.ok(
                appointmentService.getMyAppointments(user, status, page, size));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('PATIENT','DOCTOR')")
    @Operation(summary = "Cancel an appointment (its patient or its doctor)")
    @ApiResponse(responseCode = "204", description = "Cancelled")
    @ApiResponse(responseCode = "404", description = "No appointment of mine with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "Not booked anymore, or already started", content = @Content)
    public ResponseEntity<Void> cancelAppointment(
            @AuthenticationPrincipal User user,
            @Parameter(example = "1") @PathVariable Integer id,
            @Valid @RequestBody CancelAppointmentRequest request
    ) {
        appointmentService.cancelAppointment(user, id, request.reason());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Mark an appointment as completed (its doctor)")
    @ApiResponse(responseCode = "204", description = "Completed")
    @ApiResponse(responseCode = "404", description = "No appointment of mine with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "Not booked, or not started yet", content = @Content)
    public ResponseEntity<Void> completeAppointment(
            @AuthenticationPrincipal User user,
            @Parameter(example = "1") @PathVariable Integer id
    ) {
        appointmentService.completeAppointment(user, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Appointment details (its patient, its doctor, or an admin)")
    @ApiResponse(responseCode = "200", description = "The appointment")
    @ApiResponse(responseCode = "404", description = "No appointment of mine with this id", content = @Content)
    public ResponseEntity<AppointmentResponse> getAppointment(
            @AuthenticationPrincipal User user,
            @Parameter(example = "1") @PathVariable Integer id
    ) {
        return ResponseEntity.ok(
                appointmentService.getAppointment(user, id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "All appointments with optional filters (admin)")
    @ApiResponse(responseCode = "200", description = "A page of appointments")
    @ApiResponse(responseCode = "400", description = "'to' is before 'from'", content = @Content)
    public ResponseEntity<Page<AppointmentResponse>> getAllAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) Integer specialtyId,
            @Parameter(description = "Contains, case-insensitive")
            @RequestParam(required = false) String doctorName,
            @Parameter(description = "Contains, case-insensitive")
            @RequestParam(required = false) String patientName,
            @Parameter(description = "First day, yyyy-MM-dd", example = "2026-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "Last day, included, yyyy-MM-dd", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        return ResponseEntity.ok(appointmentService.getAllAppointments(
                status, specialtyId, doctorName, patientName, from, to, page, size));
    }
}