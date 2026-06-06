package com.readytoride.controller;

import com.readytoride.exception.LoginException;
import com.readytoride.exception.UserException;
import com.readytoride.model.User;
import com.readytoride.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody User user) throws UserException {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(user));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUser(@PathVariable Integer userId,
                                        @RequestParam String token) throws UserException, LoginException {
        return ResponseEntity.ok(userService.getUser(userId, token));
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(@RequestParam String token) throws UserException, LoginException {
        return ResponseEntity.ok(userService.getAllUsers(token));
    }

    @PutMapping
    public ResponseEntity<User> updateUser(@RequestBody User user,
                                           @RequestParam String token) throws UserException, LoginException {
        return ResponseEntity.ok(userService.updateUser(user, token));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<User> deleteUser(@PathVariable Integer userId,
                                           @RequestParam String token) throws UserException, LoginException {
        return ResponseEntity.ok(userService.deleteUser(userId, token));
    }
}
