package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.ReservationException;
import com.readytoride.exception.UserException;
import com.readytoride.model.Bus;
import com.readytoride.model.CUSession;
import com.readytoride.model.Reservation;
import com.readytoride.model.User;
import com.readytoride.repository.BusRepository;
import com.readytoride.service.SeatService;
import com.readytoride.repository.ReservationRepository;
import com.readytoride.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    @Autowired private ReservationRepository reservationRepo;
    @Autowired private BusRepository busRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private AuthService authService;
    @Autowired private SeatService seatService;

    @Transactional
    public Reservation bookTicket(Integer busId, Reservation reservation, String token)
            throws ReservationException, BusException, UserException, LoginException {

        CUSession session = authService.resolveSession(token);

        User user = userRepo.findById(session.getUserId())
                .orElseThrow(() -> new UserException("User not found"));

        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found with id: " + busId));

        if (!reservation.getSource().equalsIgnoreCase(bus.getRouteFrom()) ||
            !reservation.getDestination().equalsIgnoreCase(bus.getRouteTo()))
            throw new ReservationException("Bus does not serve this route");

        if (bus.getAvailableSeats() < reservation.getSeatsBooked())
            throw new ReservationException("Only " + bus.getAvailableSeats() + " seats available on this bus");

        // ── BACKEND DEPARTURE VALIDATION ──────────────────────────
        // Reject booking if travel date is today AND current time is past departure
        if (reservation.getReservationDate() != null
                && reservation.getReservationDate().equals(LocalDate.now())
                && bus.getDepartureTime() != null
                && !bus.getDepartureTime().isBlank()) {
            try {
                LocalTime departure = LocalTime.parse(
                    bus.getDepartureTime().trim(),
                    DateTimeFormatter.ofPattern("HH:mm")
                );
                if (LocalTime.now().isAfter(departure)) {
                    throw new ReservationException(
                        "Bus already departed at " + bus.getDepartureTime() +
                        ". Booking not allowed after departure."
                    );
                }
            } catch (ReservationException re) {
                throw re; // rethrow our own exception
            } catch (Exception ignored) {
                // If time parsing fails, allow booking (don't block on bad data)
            }
        }

        int seats = reservation.getSeatsBooked() == null ? 1 : reservation.getSeatsBooked();
        bus.setAvailableSeats(bus.getAvailableSeats() - seats);
        busRepo.save(bus);

        // Calculate price
        double pricePerSeat = bus.getPrice() != null ? bus.getPrice() : 400.0;
        double totalPrice   = pricePerSeat * seats;

        reservation.setReservationType("Online");
        reservation.setReservationStatus("Confirmed");
        reservation.setReservationTime(LocalTime.now().toString());
        reservation.setSeatsBooked(seats);
        reservation.setTotalPrice(totalPrice);
        reservation.setBus(bus);

        Reservation saved = reservationRepo.save(reservation);

        // FIX: book seats properly — not silently ignored
        if (reservation.getSeatNumbers() != null && !reservation.getSeatNumbers().isEmpty()) {
            List<String> seatList = Arrays.stream(reservation.getSeatNumbers().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(java.util.stream.Collectors.toList());
            try {
                seatService.bookSeats(busId, seatList, saved.getReservationId());
            } catch (Exception e) {
                // Log but don't fail the booking — seat table may not exist yet
                System.err.println("[SeatService] Could not mark seats in DB: " + e.getMessage());
            }
        }

        user.setReservation(saved);
        userRepo.save(user);

        return saved;
    }

    @Transactional
    public Reservation cancelTicket(Integer reservationId, String token)
            throws ReservationException, UserException, LoginException {

        CUSession session = authService.resolveSession(token);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ReservationException("Reservation not found with id: " + reservationId));

        if (!"admin".equalsIgnoreCase(session.getRole())) {
            User user = userRepo.findById(session.getUserId())
                    .orElseThrow(() -> new UserException("User not found"));
            if (user.getReservation() == null ||
                !user.getReservation().getReservationId().equals(reservationId))
                throw new ReservationException("You can only cancel your own reservation");
            user.setReservation(null);
            userRepo.save(user);
        }

        Bus bus = reservation.getBus();
        int seats = reservation.getSeatsBooked() != null ? reservation.getSeatsBooked() : 1;
        bus.setAvailableSeats(bus.getAvailableSeats() + seats);
        busRepo.save(bus);

        reservation.setReservationStatus("Cancelled");
        reservationRepo.save(reservation);

        // Release seats back to available
        seatService.releaseSeats(reservationId);

        return reservation;
    }

    public Reservation getReservation(Integer reservationId, String token)
            throws ReservationException, UserException, LoginException {

        CUSession session = authService.resolveSession(token);

        Reservation reservation = reservationRepo.findById(reservationId)
                .orElseThrow(() -> new ReservationException("Reservation not found with id: " + reservationId));

        if ("admin".equalsIgnoreCase(session.getRole())) return reservation;

        User user = userRepo.findById(session.getUserId())
                .orElseThrow(() -> new UserException("User not found"));

        if (user.getReservation() == null ||
            !user.getReservation().getReservationId().equals(reservationId))
            throw new ReservationException("Access denied to this reservation");

        return reservation;
    }

    public List<Reservation> getAllReservations(String token)
            throws ReservationException, LoginException {
        authService.requireAdmin(token);
        List<Reservation> list = reservationRepo.findAll();
        if (list.isEmpty()) throw new ReservationException("No reservations found");
        return list;
    }

    public List<Reservation> getReservationsByDate(LocalDate date, String token)
            throws ReservationException, LoginException {
        authService.requireAdmin(token);
        List<Reservation> list = reservationRepo.findByReservationDate(date);
        if (list.isEmpty()) throw new ReservationException("No reservations found for date: " + date);
        return list;
    }
}
