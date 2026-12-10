package com.nouha.medibook.specialty;

import com.nouha.medibook.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class SpecialtyServiceTest {

    @Mock SpecialtyRepository specialtyRepository;
    @Mock SpecialtyMapper specialtyMapper;
    @InjectMocks SpecialtyService specialtyService;

    private Specialty specialty;

    @BeforeEach
    void setUp() {
        specialty = new Specialty(1, "Cardiology");
    }

    @Test
    void updateSpecialty_whenFound_shouldChangeNameAndSave() {

        when(specialtyRepository.findById(1)).thenReturn(Optional.of(specialty));

        specialtyService.updateSpecialty(1, "Dermatology");

        assertEquals("Dermatology", specialty.getName());
        verify(specialtyRepository).save(specialty);
    }

    @Test
    void updateSpecialty_whenNotFound_shouldThrowAndNotSave() {
        when(specialtyRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> specialtyService.updateSpecialty(99, "Dermatology")
        );

        verify(specialtyRepository, never()).save(any());
    }

    @Test
    void deleteSpecialty_whenFound_shouldDelete() {
        when(specialtyRepository.findById(1)).thenReturn(Optional.of(specialty));

        specialtyService.deleteSpecialty(1);

        verify(specialtyRepository).delete(specialty);
    }

    @Test
    void deleteSpecialty_whenNotFound_shouldThrowAndNotDelete() {
        when(specialtyRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> specialtyService.deleteSpecialty(99)
        );

        verify(specialtyRepository, never()).delete(any());
    }
}