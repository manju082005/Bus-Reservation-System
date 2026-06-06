package com.readytoride.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "route_stops")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RouteStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer busId;

    @Column(nullable = false)
    private Integer stopOrder;       // 1, 2, 3...

    @Column(nullable = false)
    private String stopName;         // "Tambaram"

    private double latitude;
    private double longitude;

    @Column(nullable = false)
    private String scheduledTime;    // "08:00 AM"

    private Integer distanceFromPrev; // km from previous stop
}
