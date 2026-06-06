package com.readytoride.service;

import com.readytoride.exception.LoginException;
import com.readytoride.model.CUSession;
import com.readytoride.model.LoginDTO;
import com.readytoride.model.User;
import com.readytoride.repository.SessionRepository;
import com.readytoride.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    // Hardcoded admin credentials — replace with DB-backed admin in production
    private static final String ADMIN_EMAIL    = "admin@readytoride.com";
    private static final String ADMIN_PASSWORD = "Admin@123";
    private static final Integer ADMIN_ID      = 0;

    @Autowired private UserRepository userRepo;
    @Autowired private SessionRepository sessionRepo;

    /** User login */
    public CUSession userLogin(LoginDTO dto) throws LoginException {
        User user = userRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new LoginException("Invalid email or password"));

        if (!user.getPassword().equals(dto.getPassword()))
            throw new LoginException("Invalid email or password");

        if (sessionRepo.existsById(user.getUserLoginId()))
            throw new LoginException("User already logged in. Please logout first.");

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String displayName = user.getFirstName() + " " + user.getLastName();
        CUSession session = new CUSession(user.getUserLoginId(), "user", displayName, token, LocalDateTime.now());
        return sessionRepo.save(session);
    }

    /** User logout */
    public String userLogout(String token) throws LoginException {
        CUSession session = sessionRepo.findByUuid(token)
                .orElseThrow(() -> new LoginException("Invalid session token"));
        sessionRepo.delete(session);
        return "Logged out successfully";
    }

    /** Admin login */
    public CUSession adminLogin(LoginDTO dto) throws LoginException {
        if (!ADMIN_EMAIL.equalsIgnoreCase(dto.getEmail()))
            throw new LoginException("Invalid admin credentials");
        if (!ADMIN_PASSWORD.equals(dto.getPassword()))
            throw new LoginException("Invalid admin credentials");

        if (sessionRepo.existsById(ADMIN_ID))
            throw new LoginException("Admin already logged in");

        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        CUSession session = new CUSession(ADMIN_ID, "admin", "Administrator", token, LocalDateTime.now());
        return sessionRepo.save(session);
    }

    /** Admin logout */
    public String adminLogout(String token) throws LoginException {
        CUSession session = sessionRepo.findByUuid(token)
                .orElseThrow(() -> new LoginException("Invalid session token"));
        sessionRepo.delete(session);
        return "Admin logged out successfully";
    }

    /** Helper: resolve session or throw */
    public CUSession resolveSession(String token) throws LoginException {
        return sessionRepo.findByUuid(token)
                .orElseThrow(() -> new LoginException("Invalid or expired session. Please login again."));
    }

    /** Helper: require admin role */
    public CUSession requireAdmin(String token) throws LoginException {
        CUSession s = resolveSession(token);
        if (!"admin".equalsIgnoreCase(s.getRole()))
            throw new LoginException("Access denied. Admin privileges required.");
        return s;
    }
}
