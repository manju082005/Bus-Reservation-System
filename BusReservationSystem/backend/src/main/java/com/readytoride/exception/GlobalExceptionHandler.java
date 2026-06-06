package com.readytoride.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ErrorDetails build(Exception ex, WebRequest req) {
        return new ErrorDetails(LocalDateTime.now(), ex.getMessage(), req.getDescription(false));
    }

    @ExceptionHandler(UserException.class)
    public ResponseEntity<ErrorDetails> handleUser(UserException ex, WebRequest req) {
        return ResponseEntity.badRequest().body(build(ex, req));
    }

    @ExceptionHandler(BusException.class)
    public ResponseEntity<ErrorDetails> handleBus(BusException ex, WebRequest req) {
        return ResponseEntity.badRequest().body(build(ex, req));
    }

    @ExceptionHandler(RouteException.class)
    public ResponseEntity<ErrorDetails> handleRoute(RouteException ex, WebRequest req) {
        return ResponseEntity.badRequest().body(build(ex, req));
    }

    @ExceptionHandler(ReservationException.class)
    public ResponseEntity<ErrorDetails> handleReservation(ReservationException ex, WebRequest req) {
        return ResponseEntity.badRequest().body(build(ex, req));
    }

    @ExceptionHandler(FeedbackException.class)
    public ResponseEntity<ErrorDetails> handleFeedback(FeedbackException ex, WebRequest req) {
        return ResponseEntity.badRequest().body(build(ex, req));
    }

    @ExceptionHandler(LoginException.class)
    public ResponseEntity<ErrorDetails> handleLogin(LoginException ex, WebRequest req) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(build(ex, req));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDetails> handleValidation(MethodArgumentNotValidException ex, WebRequest req) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest()
                .body(new ErrorDetails(LocalDateTime.now(), msg, req.getDescription(false)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDetails> handleGeneral(Exception ex, WebRequest req) {
        return ResponseEntity.internalServerError().body(build(ex, req));
    }
}
