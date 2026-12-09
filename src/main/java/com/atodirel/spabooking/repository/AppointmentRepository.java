package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    boolean existsByStaffAndStartsAtLessThanAndEndsAtGreaterThan(User staff, Instant endsAt, Instant startsAt);
}
