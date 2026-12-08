package com.atodirel.spabooking.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
@Entity
@Table(name = "appointments")
@Getter
public class Appointment {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private User client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id")
    private User staff;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treatment_id")
    private Treatment treatment;

    private Instant startsAt;

    private Instant endsAt;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    private BigDecimal price;

    @Setter
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private int version;

    protected Appointment() {}

    public Appointment(User client, User staff, Treatment treatment, Instant startsAt) {
        if (client.getId().equals(staff.getId())) {
            throw new IllegalArgumentException("A client can't book an appointment with themselves");
        }
        this.client = client;
        this.staff = staff;
        this.treatment = treatment;
        this.startsAt = startsAt;
        this.endsAt = startsAt.plus(treatment.getDurationMinutes(), ChronoUnit.MINUTES);
        this.price = treatment.getPrice();
        this.status = AppointmentStatus.BOOKED;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", startsAt=" + startsAt +
                ", endsAt=" + endsAt +
                ", status=" + status +
                ", price=" + price +
                ", notes='" + notes + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", version=" + version +
                '}';
    }
}
