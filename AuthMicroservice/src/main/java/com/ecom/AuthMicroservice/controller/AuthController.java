package com.ecom.AuthMicroservice.controller;

import com.ecom.AuthMicroservice.dao.AuthResponseDAO;
import com.ecom.AuthMicroservice.dao.LoginRequestDAO;
import com.ecom.AuthMicroservice.dao.LoginResponseDAO;
import com.ecom.AuthMicroservice.dao.SignupRequestDAO;
import com.ecom.AuthMicroservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<AuthResponseDAO> signup(
            @RequestBody @Valid SignupRequestDAO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(authService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDAO> login(
            @RequestBody @Valid LoginRequestDAO request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @GetMapping("/users")
    public ResponseEntity<List<AuthResponseDAO>> getAllUsers() {

        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<AuthResponseDAO> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                authService.getUserById(id)
        );
    }
}