package com.atodirel.spabooking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;

/**
 * @author atodirel
 * @since 12/9/2026
 */
@ConfigurationProperties(prefix = "salon")
public record SalonProperties(ZoneId timeZone) {
}
