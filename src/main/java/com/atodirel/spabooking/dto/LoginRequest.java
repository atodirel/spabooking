package com.atodirel.spabooking.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @author atodirel
 * @since 12/17/2026
 */
public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password) {
}
