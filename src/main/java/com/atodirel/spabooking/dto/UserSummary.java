package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.User;

import java.util.UUID;

/**
 * @author atodirel
 * @since 11/30/2026
 */
public record UserSummary(
        UUID id,
        String name) {

    public static UserSummary from(User user) {
        return new UserSummary(user.getId(), user.getName());
    }
}
