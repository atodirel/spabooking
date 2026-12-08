package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.StaffWorkingHours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
public interface StaffWorkingHoursRepository extends JpaRepository<StaffWorkingHours, UUID> {
}
