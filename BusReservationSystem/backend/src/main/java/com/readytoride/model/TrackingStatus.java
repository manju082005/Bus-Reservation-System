package com.readytoride.model;

import lombok.*;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TrackingStatus {

    private Integer busId;
    private String  busName;
    private String  routeFrom;
    private String  routeTo;

    // Live location
    private double  currentLat;
    private double  currentLng;
    private String  currentPlaceName;   // reverse geocoded
    private String  currentArea;
    private String  currentCity;

    // Time info
    private String  currentTime;        // "08:32 AM"
    private String  currentStop;        // stop we just passed
    private String  currentStopScheduled;

    // Next stop
    private String  nextStop;
    private String  nextStopScheduled;  // "08:50 AM"
    private String  nextStopEta;        // "08:53 AM" (calculated)
    private int     delayMinutes;       // +5 = late, -2 = early, 0 = on time
    private String  delayLabel;         // "+5 min late" / "On Time" / "2 min early"

    // Speed & distance
    private double  speedKmh;
    private double  distanceToNextKm;
    private double  progressPercent;

    // All stops with status
    private List<StopStatus> stops;

    private long    timestamp;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class StopStatus {
        private String  stopName;
        private String  scheduledTime;
        private String  etaTime;
        private double  latitude;
        private double  longitude;
        private int     stopOrder;
        private String  status;   // PASSED, CURRENT, NEXT, UPCOMING
        private int     delayMinutes;
    }
}
