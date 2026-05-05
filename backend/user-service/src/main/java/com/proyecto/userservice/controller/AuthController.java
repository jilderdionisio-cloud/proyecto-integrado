package com.proyecto.userservice.controller;

import com.proyecto.userservice.dto.LoginRequest;
import com.proyecto.userservice.dto.RegisterRequest;
import com.proyecto.userservice.dto.UserResponse;
import com.proyecto.userservice.dto.DniLookupResponse;
import com.proyecto.userservice.service.DniLookupService;
import com.proyecto.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final DniLookupService dniLookupService;

    public AuthController(UserService userService, DniLookupService dniLookupService) {
        this.userService = userService;
        this.dniLookupService = dniLookupService;
    }

    @GetMapping("/dni/{dni}")
    public ResponseEntity<DniLookupResponse> lookupDni(@PathVariable String dni) {
        DniLookupResponse response = dniLookupService.lookupDni(dni);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest request) {
        UserResponse response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }
}
