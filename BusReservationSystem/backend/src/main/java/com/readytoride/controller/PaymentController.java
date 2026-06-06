package com.readytoride.controller;

import com.readytoride.exception.*;
import com.readytoride.model.PaymentRequest;
import com.readytoride.model.PaymentResponse;
import com.readytoride.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired private PaymentService paymentService;

    /** POST /api/payment/process?token= — process payment + book ticket */
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest req,
            @RequestParam String token)
            throws LoginException, BusException, ReservationException, UserException {
        PaymentResponse res = paymentService.processPayment(req, token);
        HttpStatus status = "SUCCESS".equals(res.getPaymentStatus())
            ? HttpStatus.CREATED : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(res);
    }

    /** GET /api/payment/booking/{bookingId}?token= — get booking details */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getBooking(
            @PathVariable String bookingId,
            @RequestParam String token)
            throws LoginException, ReservationException {
        return ResponseEntity.ok(paymentService.getBooking(bookingId, token));
    }
}
