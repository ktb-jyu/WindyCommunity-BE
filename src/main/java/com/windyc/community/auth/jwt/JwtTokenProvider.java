package com.windyc.community.auth.jwt;

import com.windyc.community.auth.dto.TokenInfo;
import com.windyc.community.common.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Component
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private SecretKey key;

    @PostConstruct
    protected void init() {
        key = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public TokenInfo createToken(Authentication authentication) {
        String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        Date accessTokenExpires = calculateExpiresMs(jwtProperties.accessTokenExpiration());
        Date refreshTokenExpires = calculateExpiresMs(jwtProperties.refreshTokenExpiration());

        String accessToken = buildAccessToken(authentication.getName(), authorities, accessTokenExpires);
        String refreshToken = buildRefreshToken(authentication.getName(), refreshTokenExpires);

        return new TokenInfo(accessToken, refreshToken, convertDateToLocalDateTime(accessTokenExpires), convertDateToLocalDateTime(refreshTokenExpires));
    }

    private String buildAccessToken(String subject, String authorities, Date expires) {
        return Jwts.builder()
                .subject(subject)
                .claim("auth", authorities)
                .expiration(expires)
                .signWith(key)
                .compact();
    }

    private String buildRefreshToken(String subject, Date expires) {
        return Jwts.builder()
                .subject(subject)
                .expiration(expires)
                .signWith(key)
                .compact();
    }

    private Date calculateExpiresMs(long expiresMs) {
        return new Date(System.currentTimeMillis() + expiresMs);
    }

    private LocalDateTime convertDateToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
