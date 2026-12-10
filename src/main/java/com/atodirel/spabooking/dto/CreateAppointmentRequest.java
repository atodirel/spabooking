package com.atodirel.spabooking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/9/2026
 */
public record CreateAppointmentRequest(
        @NotNull UUID clientId,
        @NotNull UUID staffId,
        @NotNull UUID treatmentId,
        @NotNull @Future OffsetDateTime startsAt) {
}
