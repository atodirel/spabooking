package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.Appointment;
import com.atodirel.spabooking.model.AppointmentStatus;
import com.atodirel.spabooking.model.RequestStatus;
import com.atodirel.spabooking.model.Treatment;
import org.apache.logging.log4j.CloseableThreadContext;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/9/2026
 */
public record AppointmentResponse(
        UUID id,
        UserSummary clientSummary,
        UserSummary staffSummary,
        Treatment treatementName,
        Instant startTime,
        Instant endTime,
        AppointmentStatus status,
        BigDecimal price
) {

    public static AppointmentResponse from (Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                UserSummary.from(appointment.getClient()),
                UserSummary.from(appointment.getStaff()),
                appointment.getTreatment(),
                appointment.getStartsAt(),
                appointment.getEndsAt(),
                appointment.getStatus(),
                appointment.getPrice()
        );
    }
}
