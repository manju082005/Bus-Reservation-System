package com.readytoride.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "feedback")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer feedbackId;

    @Min(value = 1, message = "Driver rating must be between 1 and 10")
    @Max(value = 10, message = "Driver rating must be between 1 and 10")
    private Double driverRating;

    @Min(value = 1, message = "Service rating must be between 1 and 10")
    @Max(value = 10, message = "Service rating must be between 1 and 10")
    private Double serviceRating;

    @Min(value = 1, message = "Overall rating must be between 1 and 10")
    @Max(value = 10, message = "Overall rating must be between 1 and 10")
    private Double overallRating;

    private String comments;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "Feedback date must be today or in the past")
    private LocalDate feedbackDate = LocalDate.now();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_user_login_id")
    private User user;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_bus_id")
    private Bus bus;
}
