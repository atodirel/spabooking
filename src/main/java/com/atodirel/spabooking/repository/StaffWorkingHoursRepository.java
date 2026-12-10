package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.StaffWorkingHours;
import com.atodirel.spabooking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
public interface StaffWorkingHoursRepository extends JpaRepository<StaffWorkingHours, UUID> {

    List<StaffWorkingHours> findByStaffAndDayOfWeek(User staff, DayOfWeek dayOfWeek);
}
