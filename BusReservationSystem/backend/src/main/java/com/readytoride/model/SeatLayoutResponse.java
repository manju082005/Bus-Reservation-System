package com.readytoride.model;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SeatLayoutResponse {
    private Integer busId;
    private String  busName;
    private String  busType;
    private int     totalSeats;
    private int     availableSeats;
    private int     bookedSeats;
    private String  layout;        // "2x2" or "2x3"
    private List<SeatInfo> seats;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SeatInfo {
        private String seatNumber;  // A1, A2, B1...
        private String status;      // AVAILABLE, BOOKED
        private String row;         // A, B, C...
        private int    col;         // 1, 2, 3...
        private String side;        // LEFT, RIGHT, AISLE
    }
}
