package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.ReservationException;
import com.readytoride.exception.UserException;
import com.readytoride.model.*;
import com.readytoride.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    @Autowired private PaymentRepository    paymentRepo;
    @Autowired private BusRepository        busRepo;
    @Autowired private UserRepository       userRepo;
    @Autowired private ReservationRepository reservationRepo;
    @Autowired private BusSeatRepository    seatRepo;
    @Autowired private AuthService          authService;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    // ── Process payment + book ticket atomically ──────────────
    @Transactional
    public PaymentResponse processPayment(PaymentRequest req, String token)
            throws LoginException, BusException, ReservationException, UserException {

        CUSession session = authService.resolveSession(token);
        User user = userRepo.findById(session.getUserId())
                .orElseThrow(() -> new UserException("User not found"));

        Bus bus = busRepo.findById(req.getBusId())
                .orElseThrow(() -> new BusException("Bus not found: " + req.getBusId()));

        // ── Validate departure time ───────────────────────────
        LocalDate travelDate = LocalDate.parse(req.getTravelDate());
        if (travelDate.equals(LocalDate.now()) && bus.getDepartureTime() != null) {
            try {
                LocalTime dep = LocalTime.parse(bus.getDepartureTime().trim(), TIME_FMT);
                if (LocalTime.now().isAfter(dep))
                    throw new ReservationException(
                        "Bus already departed at " + bus.getDepartureTime() + ". Payment rejected.");
            } catch (ReservationException re) { throw re; }
            catch (Exception ignored) {}
        }

        // ── Validate seats ────────────────────────────────────
        int seats = req.getSeatsBooked() != null ? req.getSeatsBooked() : 1;
        if (bus.getAvailableSeats() < seats)
            throw new ReservationException("Only " + bus.getAvailableSeats() + " seats available");

        // ── Generate booking ID ───────────────────────────────
        String bookingId = "RTR-" + String.format("%06d",
            (int)(Math.random() * 900000) + 100000);

        // ── Create PENDING payment record ─────────────────────
        Payment payment = Payment.builder()
            .bookingId(bookingId)
            .userId(user.getUserLoginId())
            .busId(bus.getBusId())
            .seatNumbers(req.getSeatNumbers())
            .amount(req.getAmount())
            .paymentMethod(req.getPaymentMethod())
            .paymentStatus(Payment.PaymentStatus.PENDING)
            .paymentDate(LocalDateTime.now())
            .build();
        paymentRepo.save(payment);

        // ── Simulate payment processing ───────────────────────
        boolean paymentSuccess = simulatePayment(req);

        if (!paymentSuccess) {
            // Mark payment FAILED — do NOT book ticket
            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
            payment.setTransactionId("FAILED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            paymentRepo.save(payment);

            return PaymentResponse.builder()
                .bookingId(bookingId)
                .transactionId(payment.getTransactionId())
                .paymentStatus("FAILED")
                .message("Payment failed. Please try again. Seat not booked.")
                .amount(req.getAmount())
                .paymentMethod(req.getPaymentMethod())
                .build();
        }

        // ── Payment SUCCESS — now book the ticket ─────────────
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

        // Create reservation
        Reservation reservation = new Reservation();
        reservation.setSource(req.getSource());
        reservation.setDestination(req.getDestination());
        reservation.setReservationDate(travelDate);
        reservation.setReservationTime(LocalTime.now().toString());
        reservation.setReservationType("Online");
        reservation.setReservationStatus("Confirmed");
        reservation.setSeatsBooked(seats);
        reservation.setSeatNumbers(req.getSeatNumbers());
        reservation.setTotalPrice(req.getAmount());
        reservation.setBus(bus);
        Reservation saved = reservationRepo.save(reservation);

        // Reduce available seats
        bus.setAvailableSeats(bus.getAvailableSeats() - seats);
        busRepo.save(bus);

        // Mark seats in bus_seats table
        if (req.getSeatNumbers() != null && !req.getSeatNumbers().isBlank()) {
            List<String> seatList = Arrays.stream(req.getSeatNumbers().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
            seatList.forEach(seatNum -> {
                seatRepo.findByBusIdAndSeatNumber(req.getBusId(), seatNum).ifPresent(seat -> {
                    seat.setStatus(BusSeat.SeatStatus.BOOKED);
                    seat.setReservationId(saved.getReservationId());
                    seatRepo.save(seat);
                });
            });
        }

        // Link reservation to user
        user.setReservation(saved);
        userRepo.save(user);

        // Update payment record
        payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
        payment.setTransactionId(txnId);
        payment.setReservationId(saved.getReservationId());
        paymentRepo.save(payment);

        String passengerName = user.getFirstName() + " " +
            (user.getLastName() != null ? user.getLastName() : "");

        return PaymentResponse.builder()
            .bookingId(bookingId)
            .transactionId(txnId)
            .paymentStatus("SUCCESS")
            .message("Payment successful! Your ticket is confirmed.")
            .amount(req.getAmount())
            .paymentMethod(req.getPaymentMethod())
            .reservationId(saved.getReservationId())
            .busName(bus.getBusName())
            .source(req.getSource())
            .destination(req.getDestination())
            .seatNumbers(req.getSeatNumbers())
            .travelDate(req.getTravelDate())
            .passengerName(passengerName.trim())
            .paymentDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")))
            .build();
    }

    // ── Get booking by ID ─────────────────────────────────────
    public PaymentResponse getBooking(String bookingId, String token)
            throws LoginException, ReservationException {
        authService.resolveSession(token);
        Payment p = paymentRepo.findByBookingId(bookingId)
            .orElseThrow(() -> new ReservationException("Booking not found: " + bookingId));

        Bus bus = busRepo.findById(p.getBusId()).orElse(null);
        User user = userRepo.findById(p.getUserId()).orElse(null);

        return PaymentResponse.builder()
            .bookingId(p.getBookingId())
            .transactionId(p.getTransactionId())
            .paymentStatus(p.getPaymentStatus().name())
            .amount(p.getAmount())
            .paymentMethod(p.getPaymentMethod())
            .reservationId(p.getReservationId())
            .busName(bus != null ? bus.getBusName() : "N/A")
            .seatNumbers(p.getSeatNumbers())
            .passengerName(user != null ? user.getFirstName() + " " + (user.getLastName()!=null?user.getLastName():"") : "N/A")
            .paymentDate(p.getPaymentDate() != null ? p.getPaymentDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")) : "")
            .build();
    }

    // ── Simulate payment (replace with Razorpay/Stripe in prod) ──
    private boolean simulatePayment(PaymentRequest req) {
        // Simulate 95% success rate
        // In production: call Razorpay/Stripe API here
        if (req.getPaymentMethod().equals("UPI") && req.getUpiId() != null
                && req.getUpiId().contains("fail")) return false;
        if (req.getPaymentMethod().equals("CARD") && req.getCardNumber() != null
                && req.getCardNumber().endsWith("0000")) return false;
        return Math.random() > 0.05; // 95% success
    }
}
