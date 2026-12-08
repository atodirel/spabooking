package com.atodirel.spabooking.model;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

/**
 * @author atodirel
 * @since 12/8/2026
 */
@Entity
@Table(name = "staff_working_hours")
@Getter
public class StaffWorkingHours {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "staff_id", nullable = false)
    private User staff;

    private LocalTime startTime;
    private LocalTime endTime;

    @Convert(converter = DayOfWeekConverter.class)
    private DayOfWeek dayOfWeek;

    protected StaffWorkingHours() {
    }

    public StaffWorkingHours(User staff, LocalTime startTime, LocalTime endTime, DayOfWeek dayOfWeek) {
        this.staff = staff;
        this.startTime = startTime;
        this.endTime = endTime;
        this.dayOfWeek = dayOfWeek;
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
    }

    @Override
    public String toString() {
        return "StaffWorkingHours{" +
                "id='" + id + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", dayOfWeek=" + dayOfWeek +
                '}';
    }
}
