package com.readytoride.controller;

import com.readytoride.exception.LoginException;
import com.readytoride.model.RouteStop;
import com.readytoride.model.TrackingStatus;
import com.readytoride.service.AuthService;
import com.readytoride.service.ScheduleTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired private ScheduleTrackingService scheduleService;
    @Autowired private AuthService authService;

    /** GET /api/schedule/{busId}/status?token= — full tracking status with timing */
    @GetMapping("/{busId}/status")
    public ResponseEntity<TrackingStatus> getStatus(
            @PathVariable Integer busId,
            @RequestParam String token) throws LoginException {
        authService.resolveSession(token);
        TrackingStatus status = scheduleService.getStatus(busId);
        if (status == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(status);
    }

    /** GET /api/schedule/{busId}/stops?token= — all stops with timings */
    @GetMapping("/{busId}/stops")
    public ResponseEntity<List<RouteStop>> getStops(
            @PathVariable Integer busId,
            @RequestParam String token) throws LoginException {
        authService.resolveSession(token);
        return ResponseEntity.ok(scheduleService.getStops(busId));
    }

    /** POST /api/schedule/{busId}/stops?token= — save stops */
    @PostMapping("/{busId}/stops")
    public ResponseEntity<List<RouteStop>> saveStops(
            @PathVariable Integer busId,
            @RequestBody List<RouteStop> stops,
            @RequestParam String token) throws LoginException {
        authService.requireAdmin(token);
        return ResponseEntity.ok(scheduleService.saveStops(busId, stops));
    }
}
