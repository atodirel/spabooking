package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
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

    @EntityGraph(attributePaths = {"client", "staff", "treatment"})
    Page<Appointment> findByClient_Email(String email, Pageable pageable);

    @EntityGraph(attributePaths = {"client", "staff", "treatment"})
    Page<Appointment> findByStaff_Email(String email, Pageable pageable);

}
