package com.nouha.medibook.appointment;

import com.nouha.medibook.doctor.DoctorProfile;
import com.nouha.medibook.slot.Slot;
import org.springframework.stereotype.Service;

@Service
public class AppointmentMapper {
    public AppointmentResponse toAppointmentResponse(Appointment appointment) {
        Slot slot = appointment.getSlot();
        DoctorProfile doctor = slot.getDoctor();
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getStatus(),
                slot.getStartAt(),
                slot.getEndAt(),
                doctor.getUser().getFirstname(),
                doctor.getUser().getLastname(),
                doctor.getSpecialty().getName(),
                doctor.getClinicAddress(),
                appointment.getPatient().getFirstname(),
                appointment.getPatient().getLastname(),
                appointment.getCancellationReason());
    }
}