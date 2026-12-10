package com.nouha.medibook.slot;

import com.nouha.medibook.appointment.AppointmentRepository;
import com.nouha.medibook.appointment.AppointmentStatus;
import com.nouha.medibook.doctor.DoctorProfile;
import com.nouha.medibook.doctor.DoctorProfileRepository;
import com.nouha.medibook.exception.BadRequestException;
import com.nouha.medibook.exception.ConflictException;
import com.nouha.medibook.exception.ResourceNotFoundException;
import com.nouha.medibook.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RequiredArgsConstructor
@Service
public class SlotService {


    private static final int SLOT_MINUTES = 30;
    private static final int MAX_DAYS_RANGE = 62;
    private final SlotRepository slotRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final SlotMapper slotMapper;
    private final Clock clock;

    public List<SlotResponse> getFreeSlotsByDate(Integer doctorId, LocalDate date) {
        if (!doctorProfileRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with ID: " + doctorId);
        }
        return slotRepository.findFreeSlots(
                        doctorId,
                        date.atStartOfDay(),
                        date.plusDays(1).atStartOfDay(),
                        LocalDateTime.now(clock))
                .stream()
                .map(slotMapper::toSlotResponse)
                .toList();
    }

    public List<LocalDate> getDaysWithFreeSlots(Integer doctorId, LocalDate from, LocalDate to) {
        if (!doctorProfileRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found with id " + doctorId);
        }
        if (to.isBefore(from)) {
            throw new BadRequestException("'to' must not be before 'from'.");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_DAYS_RANGE) {
            throw new BadRequestException(
                    "The date range is too long (maximum " + MAX_DAYS_RANGE + " days).");
        }
        return slotRepository.findFreeSlots(
                        doctorId,
                        from.atStartOfDay(),
                        to.plusDays(1).atStartOfDay(),
                        LocalDateTime.now(clock))
                .stream()
                .map(slot -> slot.getStartAt().toLocalDate())
                .distinct()
                .toList();
    }

    @Transactional
    public DoctorSlotResponse createSlot(User user, CreateSlotRequest req) {
        DoctorProfile doctor = getDoctorOrThrow(user);
        LocalDateTime start = req.startAt();
        LocalDateTime end = start.plusMinutes(SLOT_MINUTES);

        if (!start.isAfter(LocalDateTime.now(clock))) {
            throw new BadRequestException("Slots cannot start in the past.");
        }
        if (slotRepository.existsByDoctorIdAndStartAtLessThanAndEndAtGreaterThan(
                doctor.getId(), end, start)) {
            throw new ConflictException("This slot overlaps with an existing slot.");
        }
        Slot slot = slotRepository.save(Slot.builder()
                .doctor(doctor).startAt(start).endAt(end).build());
        return new DoctorSlotResponse(slot.getId(), start, end, null);
    }

    private DoctorProfile getDoctorOrThrow(User user) {
        return doctorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not found."));
    }

    @Transactional(readOnly = true)
    public List<DoctorSlotResponse> getMySlots(User user, LocalDate from, LocalDate to) {
        if (to.isBefore(from)) {
            throw new BadRequestException("'to' must not be before 'from'.");
        }
        if (ChronoUnit.DAYS.between(from, to) + 1 > 62) {
            throw new BadRequestException("The maximum range is 62 days.");
        }
        return slotRepository.findSlotsByDoctorUserId(user.getId(),
                from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }


    @Transactional
    public void deleteSlot(User user, Integer id) {
        Slot slot = slotRepository.findByIdAndDoctorUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No slot was found with ID: " + id));

        if (appointmentRepository.existsBySlotIdAndStatusNot(id, AppointmentStatus.CANCELLED)) {
            throw new ConflictException("This slot has a booked or completed appointment and cannot be deleted.");
        }

        appointmentRepository.deleteBySlotId(id);
        slotRepository.delete(slot);
    }
}
