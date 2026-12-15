package com.atodirel.spabooking.service;

import com.atodirel.spabooking.config.SalonProperties;
import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.dto.PageResponse;
import com.atodirel.spabooking.exception.BusinessRuleException;
import com.atodirel.spabooking.exception.ResourceNotFoundException;
import com.atodirel.spabooking.model.*;
import com.atodirel.spabooking.repository.AppointmentRepository;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.*;
import java.util.List;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/9/2026
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AppointmentService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final TreatmentRepository treatmentRepository;
    private final SalonProperties salonProperties;
    private final StaffWorkingHoursRepository staffWorkingHoursRepository;

    public AppointmentResponse book(String clientEmail, CreateAppointmentRequest request) {

        User client = userRepository.findByEmail(clientEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "email", clientEmail));

        User staff = userRepository.findById(request.staffId())
                .orElseThrow(() -> new ResourceNotFoundException("Staff", request.staffId()));

        Treatment treatment = treatmentRepository.findById(request.treatmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Treatment", request.treatmentId()));


        if (client.getRole() != Role.CLIENT || !client.isActive()) {
            throw new BusinessRuleException("User with id: " + client.getId() + " is not a client or is inactive");
        }

        if (staff.getRole() != Role.STAFF || !staff.isActive()) {
            throw new BusinessRuleException("User with id: " + staff.getId() + " is not a staff or is inactive");
        }

        if (!treatment.isActive()) {
            throw new BusinessRuleException("Treatment with id: " + treatment.getId() + " is inactive");
        }

        Appointment appointment = new Appointment(client, staff, treatment, request.startsAt().toInstant());
        checkTreatmentAssignedToStaff(staff, treatment);
        checkWithinWorkingHours(staff, appointment.getStartsAt(), appointment.getEndsAt());
        checkNoOverlap(staff, appointment.getStartsAt(), appointment.getEndsAt());

        try {
            Appointment saved = appointmentRepository.saveAndFlush(appointment);
            return AppointmentResponse.from(saved);
        } catch (DataAccessException e) {
            if (isBookingConflict(e)) {
                throw new BusinessRuleException("The staff member already has an appointment at this time");
            }
            throw e;
        }
    }

    private static boolean isBookingConflict(DataAccessException e) {
        if (!(e.getMostSpecificCause() instanceof SQLException sql)) {
            return false;
        }
        String state = sql.getSQLState();
        return "23P01".equals(state)   // exclusion constraint violated
                || "40P01".equals(state);  // deadlock: two concurrent inserts checking the same constraint
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getAppointmentById(String userEmail, UUID id) {
        Appointment appointment = appointmentRepository.findById(id)
                .filter(a -> isParticipant(a, userEmail))
                // 404, not 403: a 403 would confirm that the appointment exists
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
        return AppointmentResponse.from(appointment);
    }

    private static boolean isParticipant(Appointment appointment, String email) {
        return appointment.getClient().getEmail().equals(email)
                || appointment.getStaff().getEmail().equals(email);
    }

    private void checkTreatmentAssignedToStaff(User staff, Treatment treatment) {
        if (!userRepository.existsByIdAndTreatments_Id(staff.getId(), treatment.getId())){
            throw new BusinessRuleException("Staff member with id: " + staff.getId() + " is not assigned to treatment with id: " + treatment.getId());
        }
    }

    private void checkWithinWorkingHours(User staff, Instant startsAt, Instant endsAt) {
        ZoneId zone = salonProperties.timeZone();
        ZonedDateTime localStart = startsAt.atZone(zone);
        ZonedDateTime localEnd = endsAt.atZone(zone);
        DayOfWeek day = localStart.getDayOfWeek();

        if (!localStart.toLocalDate().equals(localEnd.toLocalDate())) {
            throw new BusinessRuleException("Appointment must start and end on the same day");
        }

        List<StaffWorkingHours> shifts = staffWorkingHoursRepository.findByStaffAndDayOfWeek(staff, day);
        LocalTime start = localStart.toLocalTime();
        LocalTime end = localEnd.toLocalTime();

        boolean fitsInAShift = shifts.stream()
                .anyMatch(shift -> !start.isBefore(shift.getStartTime())
                        && !end.isAfter(shift.getEndTime()));
        if (!fitsInAShift) {
            throw new BusinessRuleException("Appointment is outside of working hours");
        }
    }

    private void checkNoOverlap(User staff, Instant startsAt, Instant endsAt) {
        if (appointmentRepository.existsOverlapping(staff.getId(), startsAt, endsAt, AppointmentStatus.CANCELLED)) {
            throw new BusinessRuleException("The staff member already has an appointment at this time");
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<AppointmentResponse> getMyAppointments(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        Page<Appointment> page = switch (user.getRole()) {
            case CLIENT -> appointmentRepository.findByClient_Email(email, pageable);
            case STAFF -> appointmentRepository.findByStaff_Email(email, pageable);
            case ADMIN -> Page.empty(pageable);
        };
        return PageResponse.from(page.map(AppointmentResponse::from));
    }
}
