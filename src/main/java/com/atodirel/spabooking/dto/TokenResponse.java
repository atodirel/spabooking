package com.atodirel.spabooking.dto;

/**
 * @author atodirel
 * @since 12/17/2026
 */
public record TokenResponse (
        String token,
        long expiresInSeconds) {
}
