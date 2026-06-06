package com.readytoride.service;

import com.readytoride.exception.BusException;
import com.readytoride.exception.FeedbackException;
import com.readytoride.exception.LoginException;
import com.readytoride.exception.UserException;
import com.readytoride.model.Bus;
import com.readytoride.model.CUSession;
import com.readytoride.model.Feedback;
import com.readytoride.model.User;
import com.readytoride.repository.BusRepository;
import com.readytoride.repository.FeedbackRepository;
import com.readytoride.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    @Autowired private FeedbackRepository feedbackRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private BusRepository busRepo;
    @Autowired private AuthService authService;

    public Feedback addFeedback(Integer busId, Feedback feedback, String token)
            throws FeedbackException, UserException, BusException, LoginException {

        CUSession session = authService.resolveSession(token);

        User user = userRepo.findById(session.getUserId())
                .orElseThrow(() -> new UserException("User not found"));

        Bus bus = busRepo.findById(busId)
                .orElseThrow(() -> new BusException("Bus not found with id: " + busId));

        feedback.setUser(user);
        feedback.setBus(bus);
        return feedbackRepo.save(feedback);
    }

    public Feedback updateFeedback(Feedback feedback, String token)
            throws FeedbackException, UserException, LoginException {

        CUSession session = authService.resolveSession(token);

        Feedback existing = feedbackRepo.findById(feedback.getFeedbackId())
                .orElseThrow(() -> new FeedbackException("Feedback not found with id: " + feedback.getFeedbackId()));

        if (!"admin".equalsIgnoreCase(session.getRole()) &&
            !existing.getUser().getUserLoginId().equals(session.getUserId()))
            throw new UserException("Access denied");

        if (feedback.getComments()      != null) existing.setComments(feedback.getComments());
        if (feedback.getDriverRating()  != null) existing.setDriverRating(feedback.getDriverRating());
        if (feedback.getServiceRating() != null) existing.setServiceRating(feedback.getServiceRating());
        if (feedback.getOverallRating() != null) existing.setOverallRating(feedback.getOverallRating());

        return feedbackRepo.save(existing);
    }

    public Feedback getFeedback(Integer feedbackId, String token)
            throws FeedbackException, LoginException {
        authService.resolveSession(token);
        return feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new FeedbackException("Feedback not found with id: " + feedbackId));
    }

    public List<Feedback> getAllFeedback(String token)
            throws FeedbackException, LoginException {
        authService.resolveSession(token);
        List<Feedback> list = feedbackRepo.findAll();
        if (list.isEmpty()) throw new FeedbackException("No feedback found");
        return list;
    }
}
