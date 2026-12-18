package com.atodirel.spabooking.controller;

import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.dto.PageResponse;
import com.atodirel.spabooking.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/10/2026
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody CreateAppointmentRequest request,
            Authentication authentication) {

        AppointmentResponse createdRequestResponse = appointmentService.book(authentication.getName(),request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdRequestResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(createdRequestResponse);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getAppointmentById(
            Authentication authentication,
            @PathVariable("id") UUID id) {
        return appointmentService.getAppointmentById(authentication.getName(), id);
    }

    @GetMapping
    public PageResponse<AppointmentResponse> getMyAppointments(
            Authentication authentication,
            @PageableDefault(size = 20, sort = "startsAt") Pageable pageable) {
        return appointmentService.getMyAppointments(authentication.getName(), pageable);
    }
}
