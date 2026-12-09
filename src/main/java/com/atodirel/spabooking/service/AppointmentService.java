package com.atodirel.spabooking.service;

import com.atodirel.spabooking.config.SalonProperties;
import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.exception.ResourceNotFoundException;
import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.Role;
import com.atodirel.spabooking.model.Treatment;
import com.atodirel.spabooking.model.User;
import com.atodirel.spabooking.repository.AppointmentRepository;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author atodirel
 * @since 12/9/2026
 */
@RequiredArgsConstructor
public class AppointmentService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final TreatmentRepository treatmentRepository;
    private final SalonProperties salonProperties;
    private final StaffWorkingHoursRepository staffWorkingHoursRepository;

    public AppointmentResponse book(CreateAppointmentRequest request) {

        User client = userRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.clientId()));

        User staff = userRepository.findById(request.staffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff", request.staffId()));

        Treatment treatment = treatmentRepository.findById(request.treatementId())
                .orElseThrow(() -> new ResourceNotFoundException("Treatment", request.treatementId()));


        if (client.getRole() != Role.CLIENT || !client.isActive()) {
            throw new IllegalArgumentException("User with id: " + client.getId() + " is not a client or is inactive");
        }

        if (staff.getRole() != Role.STAFF || !staff.isActive()) {
            throw new IllegalArgumentException("User with id: " + staff.getId() + " is not a staff or is inactive");
        }

        if (!treatment.isActive()) {
            throw new IllegalArgumentException("Treatment with id: " + treatment.getId() + " is inactive");
        }

        Appointment appointment = new Appointment(client, staff, treatment, request.startAt().toInstant());

        checkWithinWorkingHours(staff, appointment.getStartsAt(), appointment.getEndsAt());
        checkNoOverlap(staff, appointment.getStartsAt(), appointment.getEndsAt());

        Appointment saved = appointmentRepository.saveAndFlush(appointment);
        return AppointmentResponse.from(saved);
    }

    private void checkWithinWorkingHours(User staff, Instant startsAt, Instant endsAt) {
        ZoneId zone = salonProperties.timeZone();
        ZonedDateTime localStart = startsAt.atZone(zone);
        ZonedDateTime localEnd = endsAt.atZone(zone);
        DayOfWeek day = localStart.getDayOfWeek();

        if (!localStart.toLocalDate().equals(localEnd.toLocalDate())) {
            throw new IllegalArgumentException("Appointment must start and end on the same day");
        }

        var workingHours = staffWorkingHoursRepository.findByStaffAndDayOfWeek(staff, day)
                .orElseThrow(() -> new IllegalArgumentException("Staff member is not working on " + day));

        if (localStart.toLocalTime().isBefore(workingHours.getStartTime()) || localEnd.toLocalTime().isAfter(workingHours.getEndTime())) {
            throw new IllegalArgumentException("Appointment is outside of working hours");
        }
    }

    private void checkNoOverlap(User staff, Instant startsAt, Instant endsAt) {
        boolean overlaps = appointmentRepository.existsByStaffAndStartsAtLessThanAndEndsAtGreaterThan(staff, endsAt, startsAt);
        if (overlaps) {
            throw new IllegalArgumentException("Appointment overlaps with an existing appointment for the staff member");
        }
    }
}
