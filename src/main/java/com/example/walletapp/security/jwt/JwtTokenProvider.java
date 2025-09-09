package com.example.walletapp.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {
    private static final int START_PART_LENGTH = 7;

    @Value("${security.spring.jwt.token.secret-key}")
    private String secret;
    @Value("${security.spring.jwt.token.expire-length.in.ms}")
    private long validInMilliseconds;

    private final UserDetailsService userDetailsService;
    private SecretKey secretKey;

    @PostConstruct
    protected void init() {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(String login, String role) {
        Date now = new Date();
        Date validUntil = new Date(now.getTime() + validInMilliseconds);
        return Jwts.builder()
                .claim("sub", login)
                .claim("role", role)
                .issuedAt(now)
                .expiration(validUntil)
                .signWith(secretKey)
                .compact();
    }

    public String resolveToken(final HttpServletRequest req) {
        String bearerToken = req.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(START_PART_LENGTH);
        }
        return null;
    }

    public boolean isValid(String token) {
        return !getClaimsFromToken(token).getExpiration().before(new Date());
    }

    public String getUserName(String token) {
        return resolveClaimFromToken(token, Claims::getSubject);
    }

    private <T> T resolveClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        return claimsResolver.apply(getClaimsFromToken(token));
    }

    private Claims getClaimsFromToken (String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Authentication getAuthentication(final String token) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(getUserName(token));
        return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    }
}
