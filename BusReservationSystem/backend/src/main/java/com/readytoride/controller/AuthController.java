package com.readytoride.controller;

import com.readytoride.exception.LoginException;
import com.readytoride.model.CUSession;
import com.readytoride.model.LoginDTO;
import com.readytoride.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService authService;

    @PostMapping("/user/login")
    public ResponseEntity<CUSession> userLogin(@Valid @RequestBody LoginDTO dto) throws LoginException {
        return ResponseEntity.ok(authService.userLogin(dto));
    }

    @PostMapping("/user/logout")
    public ResponseEntity<String> userLogout(@RequestParam String token) throws LoginException {
        return ResponseEntity.ok(authService.userLogout(token));
    }

    @PostMapping("/admin/login")
    public ResponseEntity<CUSession> adminLogin(@Valid @RequestBody LoginDTO dto) throws LoginException {
        return ResponseEntity.ok(authService.adminLogin(dto));
    }

    @PostMapping("/admin/logout")
    public ResponseEntity<String> adminLogout(@RequestParam String token) throws LoginException {
        return ResponseEntity.ok(authService.adminLogout(token));
    }
}
