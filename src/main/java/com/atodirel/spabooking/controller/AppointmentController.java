package com.atodirel.spabooking.controller;

import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<AppointmentResponse> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        AppointmentResponse createdRequestResponse = appointmentService.book(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdRequestResponse.id())
                .toUri();
        return ResponseEntity.created(location).body(createdRequestResponse);
    }

    @GetMapping("/{id}")
    public AppointmentResponse getAppointmentById(@PathVariable("id") UUID id) {
        return appointmentService.getAppointmentById(id);
    }

}
