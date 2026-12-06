package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

/**
 * @author atodirel
 * @since 12/5/2026
 */
public record UpdateRequestStatusDto(@NotNull RequestStatus status) {
}
