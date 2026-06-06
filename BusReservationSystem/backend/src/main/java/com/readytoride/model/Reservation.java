package com.readytoride.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "reservation")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reservationId;

    private String reservationStatus;
    private String reservationType;

    @FutureOrPresent(message = "Reservation date must be today or in the future")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate reservationDate;

    private String reservationTime;

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Destination is required")
    private String destination;

    @Min(value = 1, message = "At least 1 seat must be booked")
    private Integer seatsBooked = 1;

    private Double totalPrice;

    // Comma-separated seat numbers e.g. "5,6,7"
    private String seatNumbers;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bus_bus_id")
    private Bus bus;
}
