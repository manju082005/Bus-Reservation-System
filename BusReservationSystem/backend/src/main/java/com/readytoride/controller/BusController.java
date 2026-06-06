package com.readytoride.controller;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.model.Bus;
import com.readytoride.service.AuthService;
import com.readytoride.service.BusService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/buses")
public class BusController {

    @Autowired private BusService busService;
    @Autowired private AuthService authService;

    @PostMapping
    public ResponseEntity<Bus> addBus(@Valid @RequestBody Bus bus,
                                      @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.status(HttpStatus.CREATED).body(busService.addBus(bus, token));
    }

    @PutMapping
    public ResponseEntity<Bus> updateBus(@RequestBody Bus bus,
                                         @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.updateBus(bus, token));
    }

    @DeleteMapping("/{busId}")
    public ResponseEntity<Bus> deleteBus(@PathVariable Integer busId,
                                         @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.deleteBus(busId, token));
    }

    @GetMapping("/{busId}")
    public ResponseEntity<Bus> getBus(@PathVariable Integer busId,
                                      @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.getBus(busId, token));
    }

    /** Search buses by source, destination, and travel date */
    @GetMapping("/search")
    public ResponseEntity<List<Bus>> searchBuses(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(required = false) String date,
            @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.searchBusesByDate(from, to, date, token));
    }

    @GetMapping
    public ResponseEntity<List<Bus>> getAllBuses(@RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.getAllBuses(token));
    }

    @GetMapping("/type/{busType}")
    public ResponseEntity<List<Bus>> getBusesByType(@PathVariable String busType,
                                                     @RequestParam String token) throws BusException, LoginException {
        return ResponseEntity.ok(busService.getBusesByType(busType, token));
    }

    /** GET /api/buses/{busId}/status — returns timing + current status (UPCOMING/BOARDING/DEPARTED) */
    @GetMapping("/{busId}/status")
    public ResponseEntity<java.util.Map<String, Object>> getBusStatus(
            @PathVariable Integer busId,
            @RequestParam String token) throws BusException, LoginException {
        authService.resolveSession(token);
        Bus bus = busService.getBus(busId, token);

        String status = "UPCOMING";
        String message = "Boarding not started yet";
        boolean canBook = true;

        if (bus.getDepartureTime() != null && !bus.getDepartureTime().isBlank()) {
            try {
                java.time.LocalTime dep = java.time.LocalTime.parse(
                    bus.getDepartureTime().trim(),
                    java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                );
                java.time.LocalTime now = java.time.LocalTime.now();
                long minsUntilDep = java.time.Duration.between(now, dep).toMinutes();

                if (now.isAfter(dep)) {
                    status  = "DEPARTED";
                    message = "Bus departed at " + bus.getDepartureTime();
                    canBook = false;
                } else if (minsUntilDep <= 30) {
                    status  = "BOARDING";
                    message = "Boarding in progress — " + minsUntilDep + " min to departure";
                    canBook = true;
                } else {
                    status  = "UPCOMING";
                    message = "Departs at " + bus.getDepartureTime() + " (" + minsUntilDep + " min away)";
                    canBook = true;
                }
            } catch (Exception ignored) {}
        }

        return ResponseEntity.ok(java.util.Map.of(
            "busId",         bus.getBusId(),
            "busName",       bus.getBusName(),
            "departureTime", bus.getDepartureTime() != null ? bus.getDepartureTime() : "N/A",
            "arrivalTime",   bus.getArrivalTime()   != null ? bus.getArrivalTime()   : "N/A",
            "status",        status,
            "message",       message,
            "canBook",       canBook,
            "serverTime",    java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        ));
    }
}
