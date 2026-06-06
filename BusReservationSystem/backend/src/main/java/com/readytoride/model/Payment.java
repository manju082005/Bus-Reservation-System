package com.readytoride.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false)
    private String bookingId;       // RTR-000001

    private Integer reservationId;
    private Integer userId;
    private Integer busId;
    private String  seatNumbers;
    private Double  amount;
    private String  paymentMethod;  // UPI / CARD / NETBANKING

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    private String transactionId;

    private LocalDateTime paymentDate;

    public enum PaymentStatus { PENDING, SUCCESS, FAILED }
}
