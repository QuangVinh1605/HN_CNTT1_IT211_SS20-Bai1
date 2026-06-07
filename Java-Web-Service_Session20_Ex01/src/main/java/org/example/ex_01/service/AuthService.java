package org.example.ex_01.service;


import lombok.RequiredArgsConstructor;
import org.example.ex_01.dto.AuthResponse;
import org.example.ex_01.dto.LoginRequest;
import org.example.ex_01.entity.Employee;
import org.example.ex_01.entity.Token;
import org.example.ex_01.entity.TokenType;
import org.example.ex_01.repository.EmployeeRepository;
import org.example.ex_01.repository.TokenRepository;
import org.example.ex_01.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee =
                employeeRepository.findByUsername(
                        request.getUsername()
                ).orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(employee);

        String refreshToken =
                jwtService.generateRefreshToken(employee);

        tokenRepository.save(
                Token.builder()
                        .tokenValue(accessToken)
                        .tokenType(TokenType.ACCESS)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        tokenRepository.save(
                Token.builder()
                        .tokenValue(refreshToken)
                        .tokenType(TokenType.REFRESH)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        if (!jwtService.isValid(refreshToken)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token is invalid"
            );
        }

        Token storedToken = tokenRepository.findByTokenValue(refreshToken)
                .filter(token -> token.getTokenType() == TokenType.REFRESH)
                .filter(token -> !token.isExpired() && !token.isRevoked())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Refresh token is not active"
                ));

        Employee employee = storedToken.getEmployee();
        if (employee == null || !employee.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Employee is inactive"
            );
        }

        String newAccessToken = jwtService.generateAccessToken(employee);

        tokenRepository.save(
                Token.builder()
                        .tokenValue(newAccessToken)
                        .tokenType(TokenType.ACCESS)
                        .expired(false)
                        .revoked(false)
                        .employee(employee)
                        .build()
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshToken)
                .build();
    }

    @Transactional
    public void logout(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required"
            );
        }

        Employee employee = employeeRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Employee not found"
                ));

        List<Token> activeTokens = tokenRepository
                .findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(employee.getId())
                .stream()
                .map(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                    return token;
                })
                .toList();

        tokenRepository.saveAll(activeTokens);
        SecurityContextHolder.clearContext();
    }
}

