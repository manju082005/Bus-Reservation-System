package com.readytoride.controller;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.ReservationException;
import com.readytoride.model.SeatLayoutResponse;
import com.readytoride.service.AuthService;
import com.readytoride.service.SeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    @Autowired private SeatService  seatService;
    @Autowired private AuthService  authService;

    /**
     * GET /api/seats/{busId}?token=xxx
     * Returns full seat layout with status of each seat
     */
    @GetMapping("/{busId}")
    public ResponseEntity<SeatLayoutResponse> getLayout(
            @PathVariable Integer busId,
            @RequestParam String token) throws BusException, LoginException {
        authService.resolveSession(token);
        return ResponseEntity.ok(seatService.getLayout(busId));
    }

    /**
     * POST /api/seats/book
     * Body: { busId, seatNumbers: ["A1","A2"], reservationId, token }
     */
    @PostMapping("/book")
    public ResponseEntity<Map<String, Object>> bookSeats(
            @RequestBody Map<String, Object> body) throws BusException, ReservationException, LoginException {

        String  token         = (String) body.get("token");
        Integer busId         = (Integer) body.get("busId");
        Integer reservationId = (Integer) body.get("reservationId");
        @SuppressWarnings("unchecked")
        List<String> seatNumbers = (List<String>) body.get("seatNumbers");

        authService.resolveSession(token);
        List<String> booked = seatService.bookSeats(busId, seatNumbers, reservationId);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "bookedSeats", booked,
                "message", booked.size() + " seat(s) booked successfully"
        ));
    }
}
