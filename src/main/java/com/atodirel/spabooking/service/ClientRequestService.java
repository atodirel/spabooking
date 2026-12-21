package com.atodirel.spabooking.service;

import com.atodirel.spabooking.dto.CreateRequestDto;
import com.atodirel.spabooking.dto.PageResponse;
import com.atodirel.spabooking.dto.RequestResponse;
import com.atodirel.spabooking.dto.UpdateRequestDto;
import com.atodirel.spabooking.exception.ResourceNotFoundException;
import com.atodirel.spabooking.model.*;
import com.atodirel.spabooking.repository.ClientRequestRepository;
import com.atodirel.spabooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.atodirel.spabooking.repository.ClientRequestSpecifications.hasPriority;
import static com.atodirel.spabooking.repository.ClientRequestSpecifications.hasStatus;

/**
 * @author atodirel
 * @since 11/30/2026
 */

//Read one: (GET /{id})             author, staff, admin	-> 404
//Edit, Delete (PATCH /{id})        author, admin           -> 404
//Change status (PATCH /{id}/status)	staff, admin        -> 403

@Service
@Transactional
@RequiredArgsConstructor
public class ClientRequestService {

    private final UserRepository userRepository;
    private final ClientRequestRepository clientRequestRepository;

    public RequestResponse create(String userEmail, CreateRequestDto request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        ClientRequest clientRequest = new ClientRequest(
                request.title(),
                request.description(),
                request.priority(),
                user);
        ClientRequest savedClientRequest = clientRequestRepository.saveAndFlush(clientRequest);
        return RequestResponse.from(savedClientRequest);
    }

    @Transactional(readOnly = true)
    public RequestResponse getById(UUID id, String userEmail) {
        findClientRequestForUser(id , userEmail, false);

        ClientRequest clientRequest = findClientRequest(id);
        return RequestResponse.from(clientRequest);
    }

    public RequestResponse update(UUID clientRequestId, UpdateRequestDto updateRequest, String userEmail) {
        ClientRequest updatedClientRequest = findClientRequestForUser(clientRequestId, userEmail, true);

        if (updateRequest.title() != null) {
            updatedClientRequest.setTitle(updateRequest.title());
        }
        if (updateRequest.description() != null) {
            updatedClientRequest.setDescription(updateRequest.description());
        }
        if (updateRequest.priority() != null) {
            updatedClientRequest.setPriority(updateRequest.priority());
        }
        return RequestResponse.from(updatedClientRequest);
    }

    public void delete(UUID id, String userEmail) {
        ClientRequest clientRequest = findClientRequestForUser(id, userEmail, true);
        clientRequestRepository.delete(clientRequest);
    }

    @Transactional(readOnly = true)
    public PageResponse<RequestResponse> search(RequestStatus status, Priority priority, Pageable pageable) {
        Specification<ClientRequest> specification = Specification.allOf(hasStatus(status), hasPriority(priority));
        Page<RequestResponse> page = clientRequestRepository.findAll(specification, pageable).map(RequestResponse::from);
        return PageResponse.from(page);
    }

    public RequestResponse changeStatus(UUID clientRequestId, RequestStatus newStatus) {
        ClientRequest clientRequest = findClientRequest(clientRequestId);
        clientRequest.changeStatus(newStatus);
        return RequestResponse.from(clientRequest);
    }

    private ClientRequest findClientRequest(UUID id) {
        return clientRequestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client request", id));
    }

    private ClientRequest findClientRequestForUser(UUID id, String userEmail, boolean forEditing) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        return clientRequestRepository.findById(id)
                .filter(clientRequest -> {
                    if (forEditing) {
                        // Editing rules: only author or admin can edit
                        return clientRequest.getCreatedBy().getEmail().equals(userEmail)
                                || user.getRole() == Role.ADMIN;
                    } else {
                        // Reading rules: author, staff, or admin can read
                        return clientRequest.getCreatedBy().getEmail().equals(userEmail)
                                || user.getRole() == Role.STAFF
                                || user.getRole() == Role.ADMIN;
                    }
                })
                .orElseThrow(() -> new ResourceNotFoundException("Client request", id));
    }

}
