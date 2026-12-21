package com.nouha.medibook.doctor;

import com.nouha.medibook.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/doctors")
@Tag(name = "Doctors")
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    @Operation(summary = "Search doctors (public)")
    @SecurityRequirements
    public ResponseEntity<Page<DoctorResponse>> getDoctors(
            @RequestParam(required = false) Integer specialtyId,
            @Parameter(description = "Contains, case-insensitive")
            @RequestParam(required = false) String name,
            @Parameter(description = "Contains, case-insensitive")
            @RequestParam(required = false) String address,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size
    ) {
        return ResponseEntity.ok(doctorService.getDoctors(specialtyId, name, address, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one doctor (public)")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "The doctor")
    @ApiResponse(responseCode = "404", description = "No doctor with this id", content = @Content)
    public ResponseEntity<DoctorResponse> getDoctorById(
            @Parameter(example = "1") @PathVariable Integer id
    ) {
        return ResponseEntity.ok(doctorService.getDoctor(id));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Get my doctor profile (doctor)")
    public ResponseEntity<DoctorResponse> getMyProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(doctorService.getMyProfile(user));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    @Operation(summary = "Update my doctor profile (doctor)")
    @ApiResponse(responseCode = "204", description = "Updated")
    public ResponseEntity<Void> updateMyProfile(@AuthenticationPrincipal User user,
                                                @Valid @RequestBody UpdateDoctorProfileRequest request) {
        doctorService.updateMyProfile(user, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a doctor: account and profile (admin)")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "404", description = "No specialty with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "Email or license number already used", content = @Content)
    public ResponseEntity<DoctorResponse> createDoctor(@Valid @RequestBody CreateDoctorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(request));
    }
}