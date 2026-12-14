package com.atodirel.spabooking.config;

import com.atodirel.spabooking.model.Role;
import com.atodirel.spabooking.model.StaffWorkingHours;
import com.atodirel.spabooking.model.Treatment;
import com.atodirel.spabooking.model.User;
import com.atodirel.spabooking.repository.StaffWorkingHoursRepository;
import com.atodirel.spabooking.repository.TreatmentRepository;
import com.atodirel.spabooking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;


/**
 * @author atodirel
 * @since 11/30/2026
 */
@Configuration
@Profile("dev")
public class DevDataConfig {

    @Bean
    CommandLineRunner seedDevData(UserRepository userRepository,
                                  TreatmentRepository treatmentRepository,
                                  StaffWorkingHoursRepository workingHoursRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            List<Treatment> treatments = treatmentRepository.saveAll(List.of(
                    new Treatment("Massage", "Classic massage", 60, new BigDecimal("100.00")),
                    new Treatment("Facial", "Classic facial", 45, new BigDecimal("80.00")),
                    new Treatment("Manicure", "Classic manicure", 30, new BigDecimal("50.00"))
            ));

            User client = new User("Dev Client", "client@spasalon.local", passwordEncoder.encode("testPassword"), Role.CLIENT);
            User staff = new User("Dev Staff", "staff@spasalon.local", passwordEncoder.encode("testStaffPassword"), Role.STAFF);
            User client2 = new User("Dev Client 2", "client2@spasalon.local", passwordEncoder.encode("testClientPassword"), Role.CLIENT);
            treatments.forEach(staff::addTreatment);
            userRepository.saveAll(List.of(client, staff, client2));

            for (DayOfWeek day : EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)) {
                workingHoursRepository.save(
                        new StaffWorkingHours(staff, LocalTime.of(9, 0), LocalTime.of(17, 0), day));
            }
        };
    }
}
