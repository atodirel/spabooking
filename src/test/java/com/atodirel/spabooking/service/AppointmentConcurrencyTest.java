package com.atodirel.spabooking.service;

import com.atodirel.spabooking.TestcontainersConfiguration;
import com.atodirel.spabooking.dto.CreateAppointmentRequest;
import com.atodirel.spabooking.exception.BusinessRuleException;
import com.atodirel.spabooking.model.Role;
import com.atodirel.spabooking.model.StaffWorkingHours;
import com.atodirel.spabooking.model.Treatment;
import com.atodirel.spabooking.model.User;
import com.atodirel.spabooking.repository.AppointmentRepository;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author atodirel
 * @since 12/12/2026
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class AppointmentConcurrencyTest {

    @Autowired
    AppointmentService appointmentService;
    @Autowired
    AppointmentRepository appointmentRepository;
    @Autowired
    UserRepository userRepository;
    @Autowired
    TreatmentRepository treatmentRepository;
    @Autowired
    StaffWorkingHoursRepository workingHoursRepository;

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

    @AfterEach
    void cleanUp() {
        appointmentRepository.deleteAll();
        workingHoursRepository.deleteAll();
        userRepository.deleteAll();
        treatmentRepository.deleteAll();
    }

    @Test
    void onlyOneOfTwoSimultaneousBookingSucceeds() throws ExecutionException, InterruptedException, TimeoutException {
        CreateAppointmentRequest request = requestAt(massage, "2030-01-07T10:00:00");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startSignal = new CountDownLatch(1);

        Callable<String> bookTask = () -> {
            startSignal.await();
            try {
                appointmentService.book(client.getEmail(), request);
                return "OK";
            } catch (BusinessRuleException e) {
                return "Rejected";
            }
        };

        Future<String> first = executor.submit(bookTask);
        Future<String> second = executor.submit(bookTask);
        startSignal.countDown();

        List<String> results = List.of(first.get(10, TimeUnit.SECONDS),
                second.get(10, TimeUnit.SECONDS));
        executor.shutdown();

        assertThat(results).containsExactlyInAnyOrder("OK", "Rejected");
        assertThat(appointmentRepository.count()).isEqualTo(1);
    }


    private CreateAppointmentRequest requestAt(Treatment treatment, String localDateTime) {
        return new CreateAppointmentRequest(staff.getId(), treatment.getId(),
                OffsetDateTime.parse(localDateTime + "+02:00"));
    }

}
