package com.readytoride.model;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminDashboard {
    private long   totalBuses;
    private long   totalBookings;
    private long   totalUsers;
    private long   availableSeats;
    private long   bookedSeats;
    private double totalRevenue;
    private long   confirmedBookings;
    private long   cancelledBookings;
    private List<RecentBooking> recentBookings;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RecentBooking {
        private Integer reservationId;
        private String  passengerName;
        private String  busName;
        private String  from;
        private String  to;
        private String  date;
        private String  status;
        private Double  amount;
    }
}
