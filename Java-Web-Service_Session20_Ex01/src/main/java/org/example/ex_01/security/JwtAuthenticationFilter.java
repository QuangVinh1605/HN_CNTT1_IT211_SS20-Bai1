package org.example.ex_01.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.ex_01.entity.TokenType;
import org.example.ex_01.repository.TokenRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getServletPath();
        return "/api/auth/login".equals(path)
                || "/api/auth/refresh".equals(path);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header =
                request.getHeader("Authorization");

        if(header == null ||
                !header.startsWith("Bearer ")) {

            filterChain.doFilter(request,response);
            return;
        }

        String token =
                header.substring(7);

        if (!jwtService.isValid(token)) {
            response.sendError(401);
            return;
        }

        boolean validInDb =
                tokenRepository.findByTokenValue(token)
                        .map(t ->
                                t.getTokenType() == TokenType.ACCESS
                                        && !t.isRevoked()
                                        && !t.isExpired())
                        .orElse(false);

        if(!validInDb){
            response.sendError(401);
            return;
        }

        String username =
                jwtService.extractUsername(token);

        UserDetails userDetails =
                userDetailsService
                        .loadUserByUsername(username);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(auth);

        filterChain.doFilter(request,response);
    }
}


