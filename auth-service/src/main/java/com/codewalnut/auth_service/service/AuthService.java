
package com.codewalnut.auth_service.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import com.codewalnut.auth_service.dto.LoginRequest;
import com.codewalnut.auth_service.dto.LoginResponse;
import com.codewalnut.auth_service.model.User;
import com.codewalnut.auth_service.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        User user = userRepository
            .findById(request.username())
            .filter(existingUser ->
                passwordEncoder.matches(
                    request.password(),
                    existingUser.getPasswordHash()
                )
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
                )
            );

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("codewalnut-catalog")
            .subject(user.getUsername())
            .issuedAt(now)
            .expiresAt(now.plus(30, ChronoUnit.MINUTES))
            .claim(
                "roles",
                List.of(user.getRole().name())
            )
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        String token = jwtEncoder
            .encode(
                JwtEncoderParameters.from(
                    header,
                    claims
                )
            )
            .getTokenValue();

        return new LoginResponse(
            token,
            user.getRole().name()
        );
    }
}
