package com.codewalnut.auth_service.config;

import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration
public class JwtConfig {

    @Bean
    JwtEncoder jwtEncoder(
            @Value("${security.jwt.secret}")
            String secret) {

        byte[] keyBytes = secret.getBytes(
            StandardCharsets.UTF_8
        );

        if (keyBytes.length < 32) {
            throw new IllegalArgumentException(
                "JWT secret must be 32 bytes or longer"
            );
        }

        SecretKey key = new SecretKeySpec(
            keyBytes,
            "HmacSHA256"
        );

        return NimbusJwtEncoder
            .withSecretKey(key)
            .algorithm(MacAlgorithm.HS256)
            .build();
    }
}