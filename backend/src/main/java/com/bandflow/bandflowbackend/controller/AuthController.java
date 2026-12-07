package com.bandflow.bandflowbackend.controller;

import com.bandflow.bandflowbackend.dto.LoginRequest;
import com.bandflow.bandflowbackend.dto.LoginResponse;
import com.bandflow.bandflowbackend.dto.RegisterRequest;
import com.bandflow.bandflowbackend.model.User;
import com.bandflow.bandflowbackend.service.AuthService;
import com.bandflow.bandflowbackend.service.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        User user = authService.login(request.getUsername(), request.getPassword());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtService.generateToken(user);
        LoginResponse response = new LoginResponse(user.getId(), user.getUsername(), user.getName(), token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<String> getCurrentUser(@AuthenticationPrincipal Jwt jwt){
        return ResponseEntity.ok(jwt.getSubject());
    }


    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
