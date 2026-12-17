package com.atodirel.spabooking.service;

import com.atodirel.spabooking.dto.TokenResponse;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * @author atodirel
 * @since 12/17/2026
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder jwtEncoder;
    @Value("${jwt.expiration}")
    private Duration expiration;


    public TokenResponse createToken(Authentication auth) {
        Instant now = Instant.now();

        // the logged-in user's roles, e.g. ["ROLE_CLIENT"]
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // the payload: who, when, until when, which roles
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("spabooking")
                .subject(auth.getName())                 // the email
                .issuedAt(now)
                .expiresAt(now.plus(expiration))
                .claim("roles", roles)
                .build();

        // sign with HS256 and the secret key
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(token, expiration.toSeconds());
    }
}
