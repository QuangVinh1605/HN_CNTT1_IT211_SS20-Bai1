package org.example.ex_01.controller;

import lombok.RequiredArgsConstructor;
import org.example.ex_01.dto.AuthResponse;
import org.example.ex_01.dto.LoginRequest;
import org.example.ex_01.dto.RefreshTokenRequest;
import org.example.ex_01.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public AuthResponse login(
            @RequestBody LoginRequest request){

        return authService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(
            @RequestBody RefreshTokenRequest request){

        return authService.refresh(
                request.getRefreshToken()
        );
    }

    @PostMapping("/logout")
    public String logout(Authentication auth){

        authService.logout(auth);

        return "Logout success";
    }
}



