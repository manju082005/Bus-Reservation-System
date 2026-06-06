package com.readytoride.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "cu_session")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class CUSession {

    @Id
    @Column(unique = true)
    private Integer userId;

    /** Stores the role: "user" or "admin" */
    private String role;

    /** Stores the display name of the logged-in user */
    private String name;

    @Column(unique = true)
    private String uuid;

    private LocalDateTime localDateTime;
}
