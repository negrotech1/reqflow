package com.COFREM.reqflow.controller;

import com.COFREM.reqflow.dto.AuthLoginRequest;
import com.COFREM.reqflow.dto.AuthLoginResponse;
import com.COFREM.reqflow.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthLoginResponse login(@Valid @RequestBody AuthLoginRequest request) {
        return authService.login(request);
    }
}