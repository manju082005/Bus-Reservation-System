package com.readytoride.controller;

import com.readytoride.exception.LoginException;
import com.readytoride.model.BusLocation;
import com.readytoride.service.AuthService;
import com.readytoride.service.BusTrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tracking")
public class TrackingController {

    @Autowired private BusTrackingService trackingService;
    @Autowired private AuthService        authService;

    /** REST polling endpoint — GET /api/tracking/{busId}?token= */
    @GetMapping("/{busId}")
    public ResponseEntity<BusLocation> getLocation(
            @PathVariable Integer busId,
            @RequestParam String token) throws LoginException {
        authService.resolveSession(token);
        BusLocation loc = trackingService.getCurrentLocation(busId);
        if (loc == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(loc);
    }

    /** Get city coordinates for map init */
    @GetMapping("/cities")
    public ResponseEntity<Map<String, double[]>> getCityCoords() {
        return ResponseEntity.ok(trackingService.getCityCoords());
    }
}
