package com.readytoride.model;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusLocation {
    private Integer busId;
    private String  busName;
    private String  routeFrom;
    private String  routeTo;
    private double  latitude;
    private double  longitude;
    private String  placeName;      // reverse geocoded name
    private String  area;
    private String  city;
    private double  speedKmh;
    private double  progressPercent;
    private String  status;         // ON_ROUTE, AT_STOP, ARRIVED
    private String  estimatedArrival;
    private long    timestamp;
}
