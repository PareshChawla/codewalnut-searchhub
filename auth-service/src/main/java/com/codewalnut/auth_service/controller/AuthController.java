
package com.codewalnut.auth_service.controller;

import com.codewalnut.auth_service.dto.LoginRequest;
import com.codewalnut.auth_service.dto.LoginResponse;
import com.codewalnut.auth_service.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(
            AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}
