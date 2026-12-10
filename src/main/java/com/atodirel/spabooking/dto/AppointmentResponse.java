package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.AppointmentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/9/2026
 */
public record AppointmentResponse(
        UUID id,
        UserSummary client,
        UserSummary staff,
        String treatmentName,
        Instant startsAt,
        Instant endsAt,
        AppointmentStatus status,
        BigDecimal price
) {

    public static AppointmentResponse from (Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                UserSummary.from(appointment.getClient()),
                UserSummary.from(appointment.getStaff()),
                appointment.getTreatment().getName(),
                appointment.getStartsAt(),
                appointment.getEndsAt(),
                appointment.getStatus(),
                appointment.getPrice()
        );
    }
}
