package com.nouha.medibook.appointment;

import com.nouha.medibook.exception.BadRequestException;
import com.nouha.medibook.exception.ConflictException;
import com.nouha.medibook.exception.ResourceNotFoundException;
import com.nouha.medibook.slot.Slot;
import com.nouha.medibook.slot.SlotRepository;
import com.nouha.medibook.user.User;
import com.nouha.medibook.user.UserRepository;
import com.nouha.medibook.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final Clock clock;
    private final UserRepository userRepository;
    private final SlotRepository slotRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentMapper appointmentMapper;
    private static final LocalDateTime MIN_DATE = LocalDateTime.of(2000, 1, 1, 0, 0);
    private static final LocalDateTime MAX_DATE = LocalDateTime.of(2100, 1, 1, 0, 0);


    @Transactional
    public AppointmentResponse book(User patient, Integer slotId) {

        Slot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("No slot was found with ID: " + slotId));
        if (!slot.getStartAt().isAfter(LocalDateTime.now(clock))){
            throw new BadRequestException("This slot is in the past.");
        }
        if (appointmentRepository.existsBySlotIdAndStatus(slotId, AppointmentStatus.BOOKED)) {
            throw new ConflictException("This slot is already booked.");
        }
        Appointment appointment = appointmentRepository.save(Appointment.builder()
                .patient(patient)
                .slot(slot)
                .status(AppointmentStatus.BOOKED)
                .createdAt(LocalDateTime.now(clock))
                .build());
        return appointmentMapper.toAppointmentResponse(appointment);
    }


    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getMyAppointments(
            User user, AppointmentStatus status, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "slot.startAt"));

        Page<Appointment> result = switch (user.getRole()) {
            case PATIENT -> status == null
                    ? appointmentRepository.findByPatientId(user.getId(), pageable)
                    : appointmentRepository.findByPatientIdAndStatus(user.getId(), status, pageable);
            case DOCTOR -> status == null
                    ? appointmentRepository.findBySlotDoctorUserId(user.getId(), pageable)
                    : appointmentRepository.findBySlotDoctorUserIdAndStatus(user.getId(), status, pageable);
            default -> throw new BadRequestException("This account has no appointments.");
        };
        return result.map(appointmentMapper::toAppointmentResponse);
    }

    @Transactional
    public void cancelAppointment(User user, Integer id, String reason) {

        Appointment appointment = getAppointmentOrThrow(id);
        boolean patient = isPatient(appointment, user);
        if (!patient && !isDoctor(appointment,user)) {
            throw new ResourceNotFoundException("No appointment was found with ID: " + id);
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ConflictException("Only a booked appointment can be cancelled.");
        }

        if (!appointment.getSlot().getStartAt().isAfter(LocalDateTime.now(clock))) {
            throw new ConflictException("An appointment that already started cannot be cancelled.");
        }
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(reason.trim());
        appointment.setCancelledBy(patient ? CancelledBy.PATIENT : CancelledBy.DOCTOR);
        appointmentRepository.save(appointment);
    }


    @Transactional
    public void completeAppointment(User user, Integer id) {
        Appointment appointment = getAppointmentOrThrow(id);
        if (!isDoctor(appointment,user)) {
            throw new ResourceNotFoundException("No appointment was found with ID: " + id);
        }

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ConflictException("Only a booked appointment can completed.");
        }
        if (appointment.getSlot().getStartAt().isAfter(LocalDateTime.now(clock))) {
            throw new ConflictException("An appointment that hasn't started cannot be completed.");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

    }

    @Transactional
    public AppointmentResponse getAppointment(User user, Integer id) {
        Appointment appointment = getAppointmentOrThrow(id);
        boolean admin = user.getRole() == UserRole.ADMIN;
        if (!admin && !isPatient(appointment, user) && !isDoctor(appointment, user)) {
            throw new ResourceNotFoundException("No appointment was found with ID: " + id);
        }
        return appointmentMapper.toAppointmentResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> getAllAppointments(
            AppointmentStatus status, Integer specialtyId,
            String doctorName, String patientName,
            LocalDate from, LocalDate to, int page, int size) {

        if (from != null && to != null && to.isBefore(from)) {
            throw new BadRequestException("'to' must not be before 'from'.");
        }
        LocalDateTime start = from == null ? MIN_DATE : from.atStartOfDay();
        LocalDateTime end = to == null ? MAX_DATE : to.plusDays(1).atStartOfDay();

        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "slot.startAt"));

        return appointmentRepository
                .search(status, specialtyId, doctorName, patientName, start, end, pageable)
                .map(appointmentMapper::toAppointmentResponse);
    }


    private Appointment getAppointmentOrThrow(Integer id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No appointment was found with ID: " + id));
    }

    private boolean isPatient(Appointment appointment, User user) {
        return appointment.getPatient().getId().equals(user.getId());
    }

    private boolean isDoctor(Appointment appointment, User user) {
        return appointment.getSlot().getDoctor().getUser().getId().equals(user.getId());
    }
}