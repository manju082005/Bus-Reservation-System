package com.readytoride.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bus_seats",
       uniqueConstraints = @UniqueConstraint(columnNames = {"bus_id", "seat_number"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class BusSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "bus_id", nullable = false)
    private Integer busId;

    @Column(name = "seat_number", nullable = false, length = 5)
    private String seatNumber; // e.g. A1, A2, B1...

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status = SeatStatus.AVAILABLE;

    private Integer reservationId; // which booking holds this seat

    public enum SeatStatus {
        AVAILABLE, BOOKED
    }
}
