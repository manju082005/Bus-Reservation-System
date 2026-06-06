package com.readytoride.controller;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.ReservationException;
import com.readytoride.exception.UserException;
import com.readytoride.model.Reservation;
import com.readytoride.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired private ReservationService reservationService;

    @PostMapping("/book/{busId}")
    public ResponseEntity<Reservation> bookTicket(@PathVariable Integer busId,
                                                   @Valid @RequestBody Reservation reservation,
                                                   @RequestParam String token)
            throws ReservationException, BusException, UserException, LoginException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.bookTicket(busId, reservation, token));
    }

    @PutMapping("/cancel/{reservationId}")
    public ResponseEntity<Reservation> cancelTicket(@PathVariable Integer reservationId,
                                                     @RequestParam String token)
            throws ReservationException, UserException, LoginException {
        return ResponseEntity.ok(reservationService.cancelTicket(reservationId, token));
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<Reservation> getReservation(@PathVariable Integer reservationId,
                                                       @RequestParam String token)
            throws ReservationException, UserException, LoginException {
        return ResponseEntity.ok(reservationService.getReservation(reservationId, token));
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAllReservations(@RequestParam String token)
            throws ReservationException, LoginException {
        return ResponseEntity.ok(reservationService.getAllReservations(token));
    }

    @GetMapping("/by-date")
    public ResponseEntity<List<Reservation>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam String token) throws ReservationException, LoginException {
        return ResponseEntity.ok(reservationService.getReservationsByDate(date, token));
    }
}
