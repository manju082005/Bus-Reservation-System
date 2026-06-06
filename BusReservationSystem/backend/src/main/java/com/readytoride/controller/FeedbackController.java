package com.readytoride.controller;

import com.readytoride.exception.BusException;
import com.readytoride.exception.FeedbackException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.UserException;
import com.readytoride.model.Feedback;
import com.readytoride.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired private FeedbackService feedbackService;

    @PostMapping("/{busId}")
    public ResponseEntity<Feedback> addFeedback(@PathVariable Integer busId,
                                                 @Valid @RequestBody Feedback feedback,
                                                 @RequestParam String token)
            throws FeedbackException, UserException, BusException, LoginException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.addFeedback(busId, feedback, token));
    }

    @PutMapping
    public ResponseEntity<Feedback> updateFeedback(@Valid @RequestBody Feedback feedback,
                                                    @RequestParam String token)
            throws FeedbackException, UserException, LoginException {
        return ResponseEntity.ok(feedbackService.updateFeedback(feedback, token));
    }

    @GetMapping("/{feedbackId}")
    public ResponseEntity<Feedback> getFeedback(@PathVariable Integer feedbackId,
                                                 @RequestParam String token)
            throws FeedbackException, LoginException {
        return ResponseEntity.ok(feedbackService.getFeedback(feedbackId, token));
    }

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback(@RequestParam String token)
            throws FeedbackException, LoginException {
        return ResponseEntity.ok(feedbackService.getAllFeedback(token));
    }
}
