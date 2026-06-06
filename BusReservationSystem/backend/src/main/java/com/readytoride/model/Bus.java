package com.readytoride.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Entity
@Table(name = "bus")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer busId;

    @NotBlank(message = "Bus name is required")
    private String busName;

    private String driverName;

    private String busType;

    private String routeFrom;

    private String routeTo;

    private String arrivalTime;

    private String departureTime;

    @Positive(message = "Total seats must be positive")
    private Integer seats;

    private Integer availableSeats;

    private Double price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_route_id")
    @JsonIgnore
    private Route route;
}
