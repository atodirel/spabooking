package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.Priority;
import jakarta.validation.constraints.Size;

/**
 * @author atodirel
 * @since 11/30/2026
 */
public record UpdateRequestDto(
        @Size(min = 1, max = 255) String title,
        @Size(min = 1) String description,
        Priority priority) {
}
