package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.AppointmentStatus;
import com.atodirel.spabooking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    @Query("""
        select count(a) > 0 from Appointment a
        where a.staff.id = :staffId
          and a.status <> :cancelled
          and a.startsAt < :endsAt
          and a.endsAt > :startsAt
        """)
    boolean existsOverlapping(@Param("staffId") UUID staffId,
                              @Param("startsAt") Instant startsAt,
                              @Param("endsAt") Instant endsAt,
                              @Param("cancelled") AppointmentStatus cancelled);

}
