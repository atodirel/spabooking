package com.atodirel.spabooking.controller;

import com.atodirel.spabooking.TestcontainersConfiguration;
import com.atodirel.spabooking.model.Role;
import com.atodirel.spabooking.model.StaffWorkingHours;
import com.atodirel.spabooking.model.Treatment;
import com.atodirel.spabooking.model.User;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * @author atodirel
 * @since 12/16/2026
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class AppointmentSecurityTest {

    @Autowired
    MockMvc mockMvc;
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

    @BeforeEach
    void setUp() {
        massage = treatmentRepository.save(new Treatment("Massage", "Test massage", 60, new BigDecimal("100.00")));

        client = new User("Test Client", "client@test.local", "not-a-real-hash", Role.CLIENT);
        client2 = new User("Test Client2", "client2@test.local", "not-a-real-hash", Role.CLIENT);
        staff = new User("Test Staff", "staff@test.local", "not-a-real-hash", Role.STAFF);
        staff.addTreatment(massage);
        userRepository.saveAll(List.of(client, client2, staff));

        workingHoursRepository.save(
                new StaffWorkingHours(staff, LocalTime.of(9, 0), LocalTime.of(17, 0), DayOfWeek.MONDAY));
    }

    @Test
    void rejectsRequestWithoutLogin() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/appointments"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void forbidsStaffFromBooking() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/appointments")
                        .with(SecurityMockMvcRequestPostProcessors.user(staff.getEmail()).roles("STAFF"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson()))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void allowsClientToBook() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/appointments")
                        .with(SecurityMockMvcRequestPostProcessors.user(client.getEmail()).roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson()))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    @Test
    void hidesAppointmentFromOtherClient() throws Exception {
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/api/appointments")
                        .with(SecurityMockMvcRequestPostProcessors.user(client.getEmail()).roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        AssertionsForClassTypes.assertThat(location).isNotNull();
        String appointmentId = location.substring(location.lastIndexOf("/") + 1);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/appointments/" + appointmentId)
                        .with(SecurityMockMvcRequestPostProcessors.user(client2.getEmail()).roles("CLIENT")))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    private String bookingJson() {
        return """
           {"staffId": "%s", "treatmentId": "%s", "startsAt": "2030-01-07T10:00:00+02:00"}
           """.formatted(staff.getId(), massage.getId());
    }
}
