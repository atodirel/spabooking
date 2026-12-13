package com.atodirel.spabooking.repository;

import com.atodirel.spabooking.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * @author atodirel
 * @since 11/30/2026
 */
public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByIdAndTreatments_Id(UUID staffId, UUID treatmentId);

    Optional<User> findByEmail(String email);
}
