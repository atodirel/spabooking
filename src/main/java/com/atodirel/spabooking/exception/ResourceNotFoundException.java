package com.atodirel.spabooking.exception;

import java.util.UUID;

/**
 * @author atodirel
 * @since 12/2/2026
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, UUID id) {
        super(resource + " with id: " + id + " not found");
    }

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " with " + field + ": " + value + " not found");
    }
}
