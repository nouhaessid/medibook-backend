package com.nouha.medibook.specialty;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/specialties")
@Tag(name = "Specialties")
public class SpecialtyController {

    private final SpecialtyService specialtyService;

    @GetMapping
    @Operation(summary = "List all specialties (public)", description = "Public. Sorted by name.")
    @SecurityRequirements
    public ResponseEntity<List<SpecialtyResponse>> getSpecialties() {
        return ResponseEntity.ok(specialtyService.getSpecialties());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a specialty (admin)")
    @ApiResponse(responseCode = "201", description = "Created")
    @ApiResponse(responseCode = "409", description = "A specialty with this name already exists", content = @Content)
    public ResponseEntity<SpecialtyResponse> createSpecialty(
            @Valid @RequestBody SpecialtyRequest request
    ) {
        SpecialtyResponse createdSpecialty = specialtyService.createSpecialty(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSpecialty);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rename a specialty (admin)")
    @ApiResponse(responseCode = "204", description = "Updated")
    @ApiResponse(responseCode = "404", description = "No specialty with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "Specialty name already used", content = @Content)
    public ResponseEntity<Void> updateSpecialty(
            @Parameter(example = "1") @PathVariable Integer id,
            @Valid @RequestBody SpecialtyRequest request
    ) {
        specialtyService.updateSpecialty(id, request.name());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a specialty (admin)")
    @ApiResponse(responseCode = "204", description = "Deleted")
    @ApiResponse(responseCode = "404", description = "No specialty with this id", content = @Content)
    @ApiResponse(responseCode = "409", description = "Specialty is still used by doctors", content = @Content)
    public ResponseEntity<Void> deleteSpecialty(
            @Parameter(example = "1") @PathVariable Integer id
    ) {
        specialtyService.deleteSpecialty(id);
        return ResponseEntity.noContent().build();
    }
}