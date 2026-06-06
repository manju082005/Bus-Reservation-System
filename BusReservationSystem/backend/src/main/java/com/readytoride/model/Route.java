package com.readytoride.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "route")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer routeId;

    @NotBlank(message = "Route origin is required")
    private String routeFrom;

    @NotBlank(message = "Route destination is required")
    private String routeTo;

    private Integer distance;

    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "route", fetch = FetchType.LAZY)
    private List<Bus> buslist = new ArrayList<>();
}
