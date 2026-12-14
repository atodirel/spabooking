package com.atodirel.spabooking.service;

import com.atodirel.spabooking.TestcontainersConfiguration;
import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.exception.BusinessRuleException;
import com.atodirel.spabooking.exception.ResourceNotFoundException;
import com.atodirel.spabooking.model.*;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author atodirel
 * @since 12/10/2026
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class AppointmentServiceTest {

    @Autowired
    private AppointmentService appointmentService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TreatmentRepository treatmentRepository;
    @Autowired
    private StaffWorkingHoursRepository workingHoursRepository;

    private User client;
    private User client2;
    private User staff;
    private Treatment massage;
    private Treatment pedicure;

    @BeforeEach
    void setUp() {
        massage = treatmentRepository.save(new Treatment("Massage", "Test massage", 60, new BigDecimal("100.00")));
        pedicure = treatmentRepository.save(new Treatment("Pedicure", "Test pedicure", 60, new BigDecimal("150.00")));

        client = new User("Test Client", "client@test.local", "not-a-real-hash", Role.CLIENT);
        client2 = new User("Test Client2", "client2@test.local", "not-a-real-hash", Role.CLIENT);
        staff = new User("Test Staff", "staff@test.local", "not-a-real-hash", Role.STAFF);
        staff.addTreatment(massage);
        userRepository.saveAll(List.of(client, client2, staff));

        workingHoursRepository.save(
                new StaffWorkingHours(staff, LocalTime.of(9, 0), LocalTime.of(17, 0), DayOfWeek.MONDAY));
    }

    @Test
    void booksAValidAppointment() {
        // 2030-01-07 is a Monday; 10:00 in Chisinau is 08:00 UTC
        AppointmentResponse response = appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00"));

        assertThat(response.status()).isEqualTo(AppointmentStatus.BOOKED);
        assertThat(response.startsAt()).isEqualTo(Instant.parse("2030-01-07T08:00:00Z"));
        assertThat(response.endsAt()).isEqualTo(Instant.parse("2030-01-07T09:00:00Z"));
        assertThat(response.price()).isEqualByComparingTo("100.00");
    }

    @Test
    void failsToBookSameSlotTwice() {
        appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00"));
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already has an appointment");
    }

    private CreateAppointmentRequest requestAt(Treatment treatment, String localDateTime) {
        return new CreateAppointmentRequest(staff.getId(), treatment.getId(),
                OffsetDateTime.parse(localDateTime + "+02:00"));
    }

    @Test
    void allowsBackToBackAppointments() {
        AppointmentResponse responseFirst = appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00"));
        AppointmentResponse responseSecond = appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T11:00:00"));

        assertThat(responseFirst.status()).isEqualTo(AppointmentStatus.BOOKED);
        assertThat(responseSecond.status()).isEqualTo(AppointmentStatus.BOOKED);
    }

    @Test
    void rejectsAppointmentEndingAfterWorkingHours() {
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T16:30:00")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("outside of working hours");
    }

    @Test
    void rejectsAppointmentStartingBeforeWorkingHours() {
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T08:30:00")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("outside of working hours");
    }

    @Test
    void rejectsAppointmentOnDayOff() {
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-12T10:00:00")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("outside of working hours");
    }

    @Test
    void rejectsTreatmentNotOfferedByStaff() {
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), requestAt(pedicure, "2030-01-07T10:00:00")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("not assigned to treatment");
    }

    @Test
    void rejectsClientBookedAsStaff() {
        var request = new CreateAppointmentRequest(client.getId(), massage.getId(),
                OffsetDateTime.parse("2030-01-07T10:00:00+02:00"));
        assertThatThrownBy(() -> appointmentService.book(client.getEmail(), request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("is not a staff");
    }

    @Test
    void hidesAppointmentFromOtherClients() {
        AppointmentResponse booked = appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00"));
        assertThatThrownBy(() -> appointmentService.getAppointmentById(client2.getEmail(), booked.id()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");

    }

    @Test
    void showsAppointmentToItsStaffMember() {
        AppointmentResponse booked = appointmentService.book(client.getEmail(), requestAt(massage, "2030-01-07T10:00:00"));
        AppointmentResponse found = appointmentService.getAppointmentById(client.getEmail(), booked.id());
        assertThat(found.id()).isEqualTo(booked.id());
    }
}