package com.nouha.medibook.doctor;

import com.nouha.medibook.exception.ConflictException;
import com.nouha.medibook.exception.ResourceNotFoundException;
import com.nouha.medibook.specialty.Specialty;
import com.nouha.medibook.specialty.SpecialtyRepository;
import com.nouha.medibook.user.User;
import com.nouha.medibook.user.UserRepository;
import com.nouha.medibook.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@RequiredArgsConstructor
@Service
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final DoctorMapper doctorMapper;
    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<DoctorResponse> getDoctors(Integer specialtyId, String name,
                                           String address, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        String safeName = (name == null) ? "" : name;
        String safeAddress = (address == null) ? "" : address;
        return doctorProfileRepository
                .search(specialtyId, safeName, safeAddress, pageable)
                .map(doctorMapper::toDoctorResponse);
    }

    public DoctorResponse getDoctor(Integer id) {
        return doctorProfileRepository.findById(id)
                .map(doctorMapper::toDoctorResponse)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("No Doctor was found with ID: %d", id)));
    }

    @Transactional
    public DoctorResponse getMyProfile(User user) {
        return doctorMapper.toDoctorResponse(getDoctorOrThrow(user));
    }

    @Transactional
    public void updateMyProfile(User user, UpdateDoctorProfileRequest req) {
        DoctorProfile doctor = getDoctorOrThrow(user);
        doctor.setBiography(req.biography());
        doctor.setYearsOfExperience(req.yearsOfExperience());
        doctor.setClinicAddress(req.clinicAddress().trim());
    }

    @Transactional
    public DoctorResponse createDoctor(CreateDoctorRequest req) {
        String email = req.email().trim().toLowerCase(); // same normalization as your register
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("This email is already used.");
        }
        if (doctorProfileRepository.existsByLicenseNumber(req.licenseNumber().trim())) {
            throw new ConflictException("This license number is already used.");
        }
        Specialty specialty = specialtyRepository.findById(req.specialtyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No specialty was found with ID: " + req.specialtyId()));

        User user = userRepository.save(User.builder()
                .firstname(req.firstname().trim())
                .lastname(req.lastname().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .phoneNumber(req.phoneNumber() == null || req.phoneNumber().isBlank() ? null : req.phoneNumber())
                .role(UserRole.DOCTOR)
                .build());

        DoctorProfile profile = doctorProfileRepository.save(DoctorProfile.builder()
                .user(user)
                .specialty(specialty)
                .licenseNumber(req.licenseNumber().trim())
                .biography(req.biography())
                .yearsOfExperience(req.yearsOfExperience())
                .clinicAddress(req.clinicAddress().trim())
                .build());

        return doctorMapper.toDoctorResponse(profile);
    }

    private DoctorProfile getDoctorOrThrow(User user) {
        return doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found."));
    }
}