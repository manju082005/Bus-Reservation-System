package com.readytoride.model;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentResponse {
    private String  bookingId;
    private String  transactionId;
    private String  paymentStatus;   // SUCCESS / FAILED
    private String  message;
    private Double  amount;
    private String  paymentMethod;
    private Integer reservationId;
    private String  busName;
    private String  source;
    private String  destination;
    private String  seatNumbers;
    private String  travelDate;
    private String  passengerName;
    private String  paymentDate;
}
