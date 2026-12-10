package com.nouha.medibook.slot;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SlotRepository extends JpaRepository<Slot, Integer> {

    @Query("""
    select s from Slot s
    where s.doctor.id = :doctorId
      and s.startAt >= :from and s.startAt < :to
      and s.startAt > :now
      and not exists (
          select a from Appointment a
          where a.slot = s
            and a.status <> com.nouha.medibook.appointment.AppointmentStatus.CANCELLED)
    order by s.startAt
    """)
    List<Slot> findFreeSlots(@Param("doctorId") Integer doctorId,
                             @Param("from") LocalDateTime from,
                             @Param("to") LocalDateTime to,
                             @Param("now") LocalDateTime now);

    boolean existsByDoctorIdAndStartAtLessThanAndEndAtGreaterThan(
            Integer doctorId, LocalDateTime end, LocalDateTime start);

    Optional<Slot> findByIdAndDoctorUserId(Integer id, Integer userId);

    @Query("""
    select new com.nouha.medibook.slot.DoctorSlotResponse(
        s.id, s.startAt, s.endAt, a.id)
    from Slot s
    left join Appointment a
        on a.slot = s
       and a.status <> com.nouha.medibook.appointment.AppointmentStatus.CANCELLED
    where s.doctor.user.id = :userId
      and s.startAt >= :from and s.startAt < :to
    order by s.startAt
    """)
    List<DoctorSlotResponse> findSlotsByDoctorUserId(Integer userId, LocalDateTime from, LocalDateTime to);
}
