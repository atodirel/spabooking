package com.atodirel.spabooking.service;

import com.atodirel.spabooking.dto.AppointmentResponse;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.exception.BusinessRuleException;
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
import com.atodirel.spabooking.TestcontainersConfiguration;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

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
    private User staff;
    private Treatment massage;

    @BeforeEach
    void setUp() {
        massage = treatmentRepository.save(new Treatment("Massage", "Test massage", 60, new BigDecimal("100.00")));

        client = new User("Test Client", "client@test.local", "not-a-real-hash", Role.CLIENT);
        staff = new User("Test Staff", "staff@test.local", "not-a-real-hash", Role.STAFF);
        staff.addTreatment(massage);
        userRepository.saveAll(List.of(client, staff));

        workingHoursRepository.save(
                new StaffWorkingHours(staff, LocalTime.of(9, 0), LocalTime.of(17, 0), DayOfWeek.MONDAY));
    }

    @Test
    void booksAValidAppointment() {
        // 2030-01-07 is a Monday; 10:00 in Chisinau is 08:00 UTC
        var request = new CreateAppointmentRequest(client.getId(), staff.getId(), massage.getId(),
                OffsetDateTime.parse("2030-01-07T10:00:00+02:00"));

        AppointmentResponse response = appointmentService.book(request);

        assertThat(response.status()).isEqualTo(AppointmentStatus.BOOKED);
        assertThat(response.startsAt()).isEqualTo(Instant.parse("2030-01-07T08:00:00Z"));
        assertThat(response.endsAt()).isEqualTo(Instant.parse("2030-01-07T09:00:00Z"));
        assertThat(response.price()).isEqualByComparingTo("100.00");
    }

    @Test
    void failsToBookSameSlotTwice() {
        var request = new CreateAppointmentRequest(client.getId(), staff.getId(), massage.getId(),
                OffsetDateTime.parse("2030-01-07T10:00:00+02:00"));
        appointmentService.book(request);
        assertThatThrownBy(() -> appointmentService.book(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already has an appointment");
    }
}