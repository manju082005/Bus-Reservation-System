package com.readytoride.service;

import com.readytoride.model.Bus;
import com.readytoride.model.RouteStop;
import com.readytoride.model.TrackingStatus;
import com.readytoride.repository.BusRepository;
import com.readytoride.repository.RouteStopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ScheduleTrackingService {

    @Autowired private RouteStopRepository stopRepo;
    @Autowired private BusRepository       busRepo;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("hh:mm a");

    // In-memory bus progress: busId → progressRatio (0.0–1.0)
    private final Map<Integer, Double> busProgress = new ConcurrentHashMap<>();

    // ── PUBLIC API ────────────────────────────────────────────

    /**
     * Get full tracking status for a bus including timing, ETA, delay
     */
    public TrackingStatus getStatus(Integer busId) {
        Bus bus = busRepo.findById(busId).orElse(null);
        if (bus == null) return null;

        List<RouteStop> stops = stopRepo.findByBusIdOrderByStopOrder(busId);
        if (stops.isEmpty()) return buildNoStopsStatus(bus);

        // Advance simulated progress
        double progress = advanceProgress(busId, stops);

        // Current simulated position
        double[] pos = interpolatePosition(stops, progress);
        double lat = pos[0], lng = pos[1];

        // Current real time
        LocalTime now = LocalTime.now();
        String nowStr = now.format(FMT);

        // Find current & next stop based on progress
        int currentIdx = (int)(progress * (stops.size() - 1));
        currentIdx = Math.min(currentIdx, stops.size() - 1);
        int nextIdx = Math.min(currentIdx + 1, stops.size() - 1);

        RouteStop currentStop = stops.get(currentIdx);
        RouteStop nextStop    = stops.get(nextIdx);

        // Parse scheduled times
        LocalTime scheduledCurrent = parseTime(currentStop.getScheduledTime());
        LocalTime scheduledNext    = parseTime(nextStop.getScheduledTime());

        // Delay at current stop (minutes)
        int delayMins = (int) java.time.Duration.between(scheduledCurrent, now).toMinutes();

        // Distance to next stop
        double distToNext = haversineKm(lat, lng, nextStop.getLatitude(), nextStop.getLongitude());

        // Speed simulation
        double speed = 45 + Math.random() * 20; // 45–65 km/h

        // ETA to next stop
        double etaHours = distToNext / speed;
        LocalTime etaTime = now.plusMinutes((long)(etaHours * 60));
        String etaStr = etaTime.format(FMT);

        // Delay label
        String delayLabel = buildDelayLabel(delayMins);

        // Debug log
        System.out.printf("[TRACKING] Bus %d | Now: %s | Current Stop: %s (sched: %s) | Next: %s (sched: %s) | ETA: %s | Delay: %+d min | Speed: %.1f km/h%n",
            busId, nowStr, currentStop.getStopName(), currentStop.getScheduledTime(),
            nextStop.getStopName(), nextStop.getScheduledTime(), etaStr, delayMins, speed);

        // Build stop statuses
        List<TrackingStatus.StopStatus> stopStatuses = buildStopStatuses(
            stops, currentIdx, nextIdx, now, delayMins);

        return TrackingStatus.builder()
            .busId(busId)
            .busName(bus.getBusName())
            .routeFrom(bus.getRouteFrom())
            .routeTo(bus.getRouteTo())
            .currentLat(lat)
            .currentLng(lng)
            .currentPlaceName("Near " + currentStop.getStopName())
            .currentArea(currentStop.getStopName())
            .currentCity(bus.getRouteFrom())
            .currentTime(nowStr)
            .currentStop(currentStop.getStopName())
            .currentStopScheduled(currentStop.getScheduledTime())
            .nextStop(nextIdx != currentIdx ? nextStop.getStopName() : "Final Destination")
            .nextStopScheduled(nextStop.getScheduledTime())
            .nextStopEta(etaStr)
            .delayMinutes(delayMins)
            .delayLabel(delayLabel)
            .speedKmh(Math.round(speed * 10.0) / 10.0)
            .distanceToNextKm(Math.round(distToNext * 10.0) / 10.0)
            .progressPercent(Math.round(progress * 1000.0) / 10.0)
            .stops(stopStatuses)
            .timestamp(System.currentTimeMillis())
            .build();
    }

    /**
     * Get all stops for a bus (for initial load)
     */
    public List<RouteStop> getStops(Integer busId) {
        return stopRepo.findByBusIdOrderByStopOrder(busId);
    }

    /**
     * Save stops for a bus
     */
    public List<RouteStop> saveStops(Integer busId, List<RouteStop> stops) {
        stopRepo.deleteByBusId(busId);
        stops.forEach(s -> s.setBusId(busId));
        return stopRepo.saveAll(stops);
    }

    // ── PRIVATE HELPERS ───────────────────────────────────────

    private double advanceProgress(Integer busId, List<RouteStop> stops) {
        return busProgress.compute(busId, (id, prev) -> {
            if (prev == null) {
                // Start based on current time vs first/last stop
                LocalTime now   = LocalTime.now();
                LocalTime start = parseTime(stops.get(0).getScheduledTime());
                LocalTime end   = parseTime(stops.get(stops.size()-1).getScheduledTime());
                long totalMins  = java.time.Duration.between(start, end).toMinutes();
                long elapsedMins= java.time.Duration.between(start, now).toMinutes();
                if (totalMins <= 0) return 0.1;
                double p = (double) elapsedMins / totalMins;
                return Math.max(0.05, Math.min(0.95, p));
            }
            return Math.min(0.99, prev + 0.002 + Math.random() * 0.003);
        });
    }

    private double[] interpolatePosition(List<RouteStop> stops, double progress) {
        int n = stops.size();
        double scaled = progress * (n - 1);
        int i = (int) scaled;
        i = Math.min(i, n - 2);
        double frac = scaled - i;

        RouteStop a = stops.get(i);
        RouteStop b = stops.get(i + 1);

        double lat = a.getLatitude()  + (b.getLatitude()  - a.getLatitude())  * frac
                   + (Math.random() - 0.5) * 0.005;
        double lng = a.getLongitude() + (b.getLongitude() - a.getLongitude()) * frac
                   + (Math.random() - 0.5) * 0.005;
        return new double[]{lat, lng};
    }

    private List<TrackingStatus.StopStatus> buildStopStatuses(
            List<RouteStop> stops, int currentIdx, int nextIdx,
            LocalTime now, int delayMins) {

        return stops.stream().map(s -> {
            int idx    = s.getStopOrder() - 1;
            String status;
            if      (idx < currentIdx)  status = "PASSED";
            else if (idx == currentIdx) status = "CURRENT";
            else if (idx == nextIdx)    status = "NEXT";
            else                        status = "UPCOMING";

            // ETA for each upcoming stop
            LocalTime scheduled = parseTime(s.getScheduledTime());
            LocalTime eta       = scheduled.plusMinutes(delayMins);
            String etaStr       = (status.equals("PASSED")) ? "Passed" : eta.format(FMT);

            return TrackingStatus.StopStatus.builder()
                .stopName(s.getStopName())
                .scheduledTime(s.getScheduledTime())
                .etaTime(etaStr)
                .latitude(s.getLatitude())
                .longitude(s.getLongitude())
                .stopOrder(s.getStopOrder())
                .status(status)
                .delayMinutes(status.equals("PASSED") ? 0 : delayMins)
                .build();
        }).collect(Collectors.toList());
    }

    private String buildDelayLabel(int delayMins) {
        if (delayMins == 0)       return "On Time";
        if (delayMins > 0)        return "+" + delayMins + " min late";
        return Math.abs(delayMins) + " min early";
    }

    private LocalTime parseTime(String timeStr) {
        try {
            return LocalTime.parse(timeStr.toUpperCase(), FMT);
        } catch (Exception e) {
            return LocalTime.now();
        }
    }

    /** Haversine formula — distance in km */
    private double haversineKm(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng/2)*Math.sin(dLng/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    private TrackingStatus buildNoStopsStatus(Bus bus) {
        return TrackingStatus.builder()
            .busId(bus.getBusId()).busName(bus.getBusName())
            .routeFrom(bus.getRouteFrom()).routeTo(bus.getRouteTo())
            .currentTime(LocalTime.now().format(FMT))
            .currentPlaceName("No stops defined")
            .stops(Collections.emptyList())
            .timestamp(System.currentTimeMillis())
            .build();
    }
}
