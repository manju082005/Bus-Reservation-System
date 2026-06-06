package com.readytoride.controller;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.model.AdminDashboard;
import com.readytoride.model.Bus;
import com.readytoride.model.Reservation;
import com.readytoride.model.SeatLayoutResponse;
import com.readytoride.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired private AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboard> dashboard(@RequestParam String token) throws LoginException {
        return ResponseEntity.ok(adminService.getDashboard(token));
    }

    @GetMapping("/buses")
    public ResponseEntity<List<Bus>> buses(@RequestParam String token) throws LoginException {
        return ResponseEntity.ok(adminService.getAllBuses(token));
    }

    @PostMapping("/buses")
    public ResponseEntity<Bus> addBus(@RequestBody Bus bus, @RequestParam String token)
            throws LoginException, BusException {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addBus(bus, token));
    }

    @PutMapping("/buses/{id}")
    public ResponseEntity<Bus> updateBus(@PathVariable Integer id, @RequestBody Bus bus,
            @RequestParam String token) throws LoginException, BusException {
        return ResponseEntity.ok(adminService.updateBus(id, bus, token));
    }

    @DeleteMapping("/buses/{id}")
    public ResponseEntity<Void> deleteBus(@PathVariable Integer id, @RequestParam String token)
            throws LoginException, BusException {
        adminService.deleteBus(id, token);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<Reservation>> bookings(@RequestParam String token) throws LoginException {
        return ResponseEntity.ok(adminService.getAllBookings(token));
    }

    @GetMapping("/seats/{busId}")
    public ResponseEntity<SeatLayoutResponse> seats(@PathVariable Integer busId,
            @RequestParam String token) throws LoginException, BusException {
        return ResponseEntity.ok(adminService.getSeats(busId, token));
    }

    @PutMapping("/seats/{busId}/{seatNumber}")
    public ResponseEntity<?> toggleSeat(@PathVariable Integer busId,
            @PathVariable String seatNumber, @RequestParam String token)
            throws LoginException, BusException {
        return ResponseEntity.ok(adminService.toggleSeat(busId, seatNumber, token));
    }
}
