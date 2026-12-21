package com.atodirel.spabooking.controller;

import com.atodirel.spabooking.dto.*;
import com.atodirel.spabooking.model.Priority;
import com.atodirel.spabooking.model.RequestStatus;
import com.atodirel.spabooking.service.ClientRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/1/2026
 */
@RestController
@RequestMapping("/api/client-requests")
@RequiredArgsConstructor
public class ClientRequestController {

    private final ClientRequestService clientRequestService;

    @GetMapping("/{id}")
    public RequestResponse getById(@PathVariable UUID id, Authentication authentication) {
        return clientRequestService.getById(id, authentication.getName());
    }

    @PostMapping
    public ResponseEntity<RequestResponse> createClientRequest(@Valid @RequestBody CreateRequestDto request, Authentication authentication) {
        RequestResponse createdRequestResponse = clientRequestService.create(authentication.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdRequestResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(createdRequestResponse);
    }

    @PatchMapping("/{id}")
    public RequestResponse updateClientRequest(@PathVariable UUID id,
                                               @Valid @RequestBody UpdateRequestDto updateRequest,
                                               Authentication authentication) {
        return clientRequestService.update(id, updateRequest, authentication.getName());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public RequestResponse updateClientRequestStatus(@PathVariable UUID id,
                                                     @Valid @RequestBody UpdateRequestStatusDto updateRequest) {
        return clientRequestService.changeStatus(id, updateRequest.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClientRequest(@PathVariable UUID id,
                                    Authentication authentication) {
        clientRequestService.delete(id, authentication.getName());
    }

    @GetMapping
    public PageResponse<RequestResponse> search(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Priority priority,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return clientRequestService.search(status, priority, pageable);
    }
}
