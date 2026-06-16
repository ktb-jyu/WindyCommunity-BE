package com.windyc.community.auth.jwt;

import com.windyc.community.auth.dto.TokenInfo;
import com.windyc.community.common.config.JwtProperties;
import com.windyc.community.common.exception.BusinessException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

import static com.windyc.community.auth.exception.AuthErrorCode.EXPIRED_AUTHENTICATION;
import static com.windyc.community.auth.exception.AuthErrorCode.FAILED_AUTHENTICATION;

@Slf4j
@RequiredArgsConstructor
@Component
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private SecretKey key;

    @PostConstruct
    protected void init() {
        key = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public TokenInfo createToken(Long userId, String email, String role) {
        Date accessTokenExpires = calculateExpiresMs(jwtProperties.accessTokenExpiration());
        Date refreshTokenExpires = calculateExpiresMs(jwtProperties.refreshTokenExpiration());

        String accessToken = buildAccessToken(email, userId, role, accessTokenExpires);
        String refreshToken = buildRefreshToken(email, userId, refreshTokenExpires);

        return new TokenInfo(accessToken, refreshToken, convertDateToLocalDateTime(accessTokenExpires), convertDateToLocalDateTime(refreshTokenExpires));
    }

    public Long extractUserId(String token) {
        try {
            return Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("id", Long.class);
        } catch (ExpiredJwtException e) {
            log.debug("Expired JWT Token");
            throw new BusinessException(EXPIRED_AUTHENTICATION);
        } catch (Exception e) {
            log.debug("Invalid JWT Token");
            throw new BusinessException(FAILED_AUTHENTICATION);
        }
    }

    public String extractRole(String token){
        try {
            return Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("auth", String.class);
        } catch (ExpiredJwtException e) {
            log.debug("Expired JWT Token");
            throw new BusinessException(EXPIRED_AUTHENTICATION);
        } catch (Exception e) {
            log.debug("Invalid JWT Token");
            throw new BusinessException(FAILED_AUTHENTICATION);
        }
    }

    private String buildAccessToken(String subject, Long userId, String authorities, Date expires) {
        return Jwts.builder()
                .subject(subject)
                // 권한(USER/ADMIN)
                .claim("auth", authorities)
                .claim("id", userId)
                .expiration(expires)
                .signWith(key)
                .compact();
    }

    private String buildRefreshToken(String subject, Long userId, Date expires) {
        return Jwts.builder()
                .subject(subject)
                .claim("id", userId)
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
