package com.readytoride.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRequest {

    @NotNull  private Integer busId;
    @NotNull  private Integer seatsBooked;
    @NotBlank private String  seatNumbers;   // "A1,A2"
    @NotBlank private String  source;
    @NotBlank private String  destination;
    @NotBlank private String  travelDate;    // "2024-12-01"
    @NotNull  private Double  amount;
    @NotBlank private String  paymentMethod; // UPI / CARD / NETBANKING

    // Payment method details (simulated)
    private String upiId;
    private String cardNumber;   // last 4 digits only
    private String bankName;
}
