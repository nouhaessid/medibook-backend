package com.nouha.medibook.appointment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    boolean existsBySlotIdAndStatus(Integer slotId, AppointmentStatus status);

    @EntityGraph(attributePaths = {"slot", "slot.doctor", "slot.doctor.user",
            "slot.doctor.specialty", "patient"})
    Page<Appointment> findByPatientId(Integer patientId, Pageable pageable);

    @EntityGraph(attributePaths = {"slot", "slot.doctor", "slot.doctor.user",
            "slot.doctor.specialty", "patient"})
    Page<Appointment> findByPatientIdAndStatus(Integer patientId, AppointmentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"slot", "slot.doctor", "slot.doctor.user",
            "slot.doctor.specialty", "patient"})
    Page<Appointment> findBySlotDoctorUserId(Integer userId, Pageable pageable);

    @EntityGraph(attributePaths = {"slot", "slot.doctor", "slot.doctor.user",
            "slot.doctor.specialty", "patient"})
    Page<Appointment> findBySlotDoctorUserIdAndStatus(Integer userId, AppointmentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"slot", "slot.doctor", "slot.doctor.user",
            "slot.doctor.specialty", "patient"})
    @Query("""
        select a from Appointment a
        join a.slot s
        join s.doctor d
        join d.user du
        join a.patient p
        where (:status is null or a.status = :status)
          and (:specialtyId is null or d.specialty.id = :specialtyId)
          and (:from is null or s.startAt >= :from)
          and (:to is null or s.startAt < :to)
          and lower(concat(du.firstname, ' ', du.lastname))
              like lower(concat('%', coalesce(:doctorName, ''), '%'))
          and lower(concat(p.firstname, ' ', p.lastname))
              like lower(concat('%', coalesce(:patientName, ''), '%'))
        """)
    Page<Appointment> search(AppointmentStatus status,
                             Integer specialtyId,
                             String doctorName,
                             String patientName,
                             LocalDateTime from,
                             LocalDateTime to,
                             Pageable pageable);

    boolean existsBySlotIdAndStatusNot(Integer slotId, AppointmentStatus status);

    void deleteBySlotId(Integer slotId);
}