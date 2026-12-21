package com.atodirel.spabooking.controller;

import com.atodirel.spabooking.TestcontainersConfiguration;
import com.atodirel.spabooking.model.*;
import com.atodirel.spabooking.repository.ClientRequestRepository;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.List;

/**
 * @author atodirel
 * @since 12/21/2026
 */

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
public class ClientRequestSecurityTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired private ClientRequestRepository clientRequestRepository;

    private ClientRequest request;
    private User client;
    private User client2;
    private User staff;
    private Treatment massage;

    @BeforeEach
    void setUp() {
        client = new User("Test Client", "client@test.local", "not-a-real-hash", Role.CLIENT);
        client2 = new User("Test Client2", "client2@test.local", "not-a-real-hash", Role.CLIENT);
        staff = new User("Test Staff", "staff@test.local", "not-a-real-hash", Role.STAFF);
        userRepository.saveAll(List.of(client, client2, staff));

        request = clientRequestRepository.save(new ClientRequest("Title", "Description", Priority.LOW, client));

    }

    @Test
    void hidesRequestFromOtherClient() throws Exception {
        mockMvc.perform(get("/api/client-requests/" + request.getId())
                        .with(user(client2.getEmail()).roles("CLIENT")))
                .andExpect(status().isNotFound());
    }

    //another client reads someone's request: 404;
    @Test
    void forbiddenReadByOtherClient() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/client-requests")
                        .with(SecurityMockMvcRequestPostProcessors.httpBasic(client.getEmail(), client.getPasswordHash())))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }


    @Test
    void staffCanReadRequest() throws Exception {
        mockMvc.perform(get("/api/client-requests/" + request.getId())
                        .with(user(staff.getEmail()).roles("STAFF")))
                .andExpect(status().isOk());
    }

    @Test
    void clientCannotChangeStatus() throws Exception {
        mockMvc.perform(patch("/api/client-requests/" + request.getId() + "/status")
                        .with(user(client.getEmail()).roles("CLIENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void staffCanChangeStatus() throws Exception {
        mockMvc.perform(patch("/api/client-requests/" + request.getId() + "/status")
                        .with(user(staff.getEmail()).roles("STAFF"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson()))
                .andExpect(status().isOk());
    }

    private String statusJson() {
        return """
               {"status": "IN_PROGRESS"}
               """;
    }
}
