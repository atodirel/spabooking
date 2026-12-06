package com.atodirel.spabooking.dto;

import com.atodirel.spabooking.model.Priority;
import com.atodirel.spabooking.model.ClientRequest;
import com.atodirel.spabooking.model.RequestStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * @author atodirel
 * @since 11/30/2026
 */
public record RequestResponse(
        UUID id,
        String title,
        String description,
        Priority priority,
        String category,
        RequestStatus status,
        UserSummary createdBy,
        UserSummary assignedTo,
        Instant createdAt,
        Instant updatedAt) {

    public static RequestResponse from(ClientRequest clientRequest) {
        return new RequestResponse(
                clientRequest.getId(),
                clientRequest.getTitle(),
                clientRequest.getDescription(),
                clientRequest.getPriority(),
                clientRequest.getCategory(),
                clientRequest.getStatus(),
                UserSummary.from(clientRequest.getCreatedBy()),
                clientRequest.getAssignedTo() == null ? null : UserSummary.from(clientRequest.getAssignedTo()),
                clientRequest.getCreatedAt(),
                clientRequest.getUpdatedAt()
        );
    }

}
