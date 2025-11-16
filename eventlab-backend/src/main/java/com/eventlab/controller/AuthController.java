package com.eventlab.controller;

import com.eventlab.dto.AuthResponse;
import com.eventlab.dto.RegisterRequest;
import com.eventlab.model.User;
import com.eventlab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = userService.register(request);
            AuthResponse response = new AuthResponse(
                    "User registered successfully",
                    user.getUserId(),
                    user.getAccountType().toString()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody RegisterRequest request) {
        try {
            User user = userService.login(request.getEmail(), request.getPassword());
            AuthResponse response = new AuthResponse(
                    "Login successful",
                    user.getUserId(),
                    user.getAccountType().toString()
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
