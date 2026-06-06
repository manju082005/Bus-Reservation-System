package com.readytoride.service;

import com.readytoride.exception.LoginException;
import com.readytoride.exception.UserException;
import com.readytoride.model.CUSession;
import com.readytoride.model.User;
import com.readytoride.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired private UserRepository userRepo;
    @Autowired private AuthService authService;

    public User register(User user) throws UserException {
        if (userRepo.findByEmail(user.getEmail()).isPresent())
            throw new UserException("Email already registered: " + user.getEmail());
        return userRepo.save(user);
    }

    public User getUser(Integer userId, String token) throws UserException, LoginException {
        CUSession session = authService.resolveSession(token);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserException("User not found with id: " + userId));

        if ("admin".equalsIgnoreCase(session.getRole()) || session.getUserId().equals(userId))
            return user;

        throw new UserException("Access denied");
    }

    public List<User> getAllUsers(String token) throws UserException, LoginException {
        authService.requireAdmin(token);
        List<User> users = userRepo.findAll();
        if (users.isEmpty()) throw new UserException("No users found");
        return users;
    }

    public User updateUser(User user, String token) throws UserException, LoginException {
        CUSession session = authService.resolveSession(token);
        User existing = userRepo.findById(user.getUserLoginId())
                .orElseThrow(() -> new UserException("User not found with id: " + user.getUserLoginId()));

        if (!"admin".equalsIgnoreCase(session.getRole()) && !session.getUserId().equals(user.getUserLoginId()))
            throw new UserException("Access denied");

        if (user.getFirstName() != null) existing.setFirstName(user.getFirstName());
        if (user.getLastName()  != null) existing.setLastName(user.getLastName());
        if (user.getEmail()     != null) existing.setEmail(user.getEmail());
        if (user.getContact()   != null) existing.setContact(user.getContact());
        if (user.getPassword()  != null) existing.setPassword(user.getPassword());

        return userRepo.save(existing);
    }

    public User deleteUser(Integer userId, String token) throws UserException, LoginException {
        CUSession session = authService.resolveSession(token);
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new UserException("User not found with id: " + userId));

        if (!"admin".equalsIgnoreCase(session.getRole()) && !session.getUserId().equals(userId))
            throw new UserException("Access denied");

        userRepo.delete(user);
        return user;
    }
}
