package com.windyc.community.auth.service;

import com.windyc.community.auth.domain.RefreshToken;
import com.windyc.community.auth.dto.*;
import com.windyc.community.auth.jwt.JwtTokenProvider;
import com.windyc.community.auth.repository.RefreshTokenRepository;
import com.windyc.community.common.exception.BusinessException;
import com.windyc.community.user.domain.User;
import com.windyc.community.user.dto.UserSummary;
import com.windyc.community.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.windyc.community.auth.exception.AuthErrorCode.FAILED_AUTHENTICATION;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final RefreshTokenRepository refreshTokenRepository;

    private static final String USER_AGENT_HEADER = "User-Agent";
    private static final Integer MAX_REFRESH_TOKEN_SAVED = 5;
    public static final String REFRESH_TOKEN_COOKIE = "Refresh-Token";

    @Transactional
    public LoginResponse login(SignInRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(request.email(), request.password());
        Authentication authentication = authenticate(authToken);

        /* 토큰 생성시 필요한 정보를 UserDetails에서 꺼내야 할까, 부가 정보 제공을 위한 userService.getuserByEmail()에서 가져온 User 객체에서 꺼내야 할까?
         * User: API의 핵심이 아닌, 부가 정보다. 나중에 사용자 정보를 제공하지 않도록 변경하는 등 응답 방식이 바뀐다면 User 객체를 추가적으로 조회하지 않을 수 있다.
         * UserDetails: User에 비해 코드 길이가 길어서 가독성이 낮고, 추가적인 객체 생성이 필요하다.
         * => 둘 다 동일한 결과물을 반환하지만, 변동 여지가 있는 부가 정보에 의존하지 않는 게 나을 것 같다.
         */
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        TokenInfo tokenInfo = jwtTokenProvider.createToken(
                Objects.requireNonNull(userDetails).getUserId(),
                userDetails.getEmail(),
                userDetails.getAuthorities().iterator().next().getAuthority()
        );

        User user = userService.getUserByEmail(request.email());
        issueRefreshToken(user, tokenInfo.refreshToken(), getClientIp(servletRequest), servletRequest.getHeader(USER_AGENT_HEADER), tokenInfo.refreshTokenExpiresAt());

        String refreshTokenCookie = putRefreshTokenInCookie(tokenInfo.refreshToken(), tokenInfo.refreshTokenExpiresAt()).toString();
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie);

        UserSummary userInfo = UserSummary.from(user);
        return LoginResponse.of(AccessTokenResponse.of(tokenInfo), userInfo);
    }

    @Transactional
    public AccessTokenResponse reissueToken(String requestToken, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        // refresh token 클레임에서 사용자 id 추출
        Long userId = jwtTokenProvider.extractUserId(requestToken);

        // DB에서 제거(만료 또는 최대 개수 초과)되었거나 존재하지 않는 토큰이면 예외 반환
        RefreshToken oldRefreshToken = refreshTokenRepository.findByUserIdAndToken(userId, requestToken)
                // 보안과 직결된 부분이기 때문에 구체적인 에러 코드를 반환하여 힌트를 제공하는 것보다 추상적으로 실패만 알려서 다시 로그인하도록 하는 게 낫다.
                .orElseThrow(() -> new BusinessException(FAILED_AUTHENTICATION));

        User user = oldRefreshToken.getUser();
        TokenInfo newToken = jwtTokenProvider.createToken(user.getId(), user.getEmail(), user.getRole().name());

        oldRefreshToken.rotate(newToken.refreshToken(),
                servletRequest.getHeader(USER_AGENT_HEADER),
                getClientIp(servletRequest),
                newToken.refreshTokenExpiresAt());

        String refreshTokenCookie = putRefreshTokenInCookie(newToken.refreshToken(), newToken.refreshTokenExpiresAt()).toString();
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie);
        return AccessTokenResponse.of(newToken);
    }

    /* 계정 상태 검증을 비밀번호 확인 전에 진행하여 예외를 반환
     * SpringSecurity는 B2C 웹 서비스의 UX를 충족하지 못한다.
     *   - Timing Attack(응답시간 차이 공격) 방어를 비활성화 유저 대상으로는 진행하지 않고 바로 예외 반환하여 보안 미흡
     *   - 비밀번호가 일치하는지 검증하지 않음
     *   - 비밀번호 일치 여부에 따라 인증 절차 후 활성화 redirection 등 편의 서비스 제공 어려움
     * 현재는 해당되지 않지만, 계정 상태 관련 정책을 도입한다면 CustomAuthenticationProvider를 직접 구현해야 한다.
     */
    private Authentication authenticate(UsernamePasswordAuthenticationToken authToken) {
        try {
            /* 내부적으로 CustomUserDetailsService 실행
             * Timing Attack 방어: 유저 조회에 실패해도 DaoAuthenticationProvider가 가짜 객체로 passwordEncoder.matches() 수행
             */
            return authManager.authenticate(authToken);
        } catch (BadCredentialsException e) {
            // DaoAuthenticationProvider의 hideUserNotFoundExceptions 옵션으로 ID 오류 UsernameNotFoundException, 비밀번호 오류 BadCredentialsException 모두 BadCredentialsException로 반환
            log.debug(e.getMessage());
            throw new BusinessException(FAILED_AUTHENTICATION);
        }
    }

    private void issueRefreshToken(User user, String tokenValue, String ip, String userAgent, LocalDateTime expireAt) {
        checkAndDeleteSavedTokens(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(tokenValue)
                .userAgent(userAgent)
                .ipAddress(ip)
                .expireAt(expireAt)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    // 추후 프록시 등을 적용하면 헤더 검증 우선하도록 수정
    private String getClientIp(HttpServletRequest servletRequest) {
        return servletRequest.getRemoteAddr();
    }

    /* 최대 개수(5) 이상 토큰을 보유하고 있다면, 만료된 토큰이나 가장 오래된 토큰 삭제
     * IP, UserAgent가 동일한 경우 update 방식: 와이파이만 바뀌어도 IP가 바뀔 수 있다.
     * Device ID 도입: 클라이언트(기기)에서 ID를 생성 및 저장하여 device_id 컬럼으로 비교할 수 있으나, 클라이언트가 구현되어 있지 않으므로 우선 최대 개수만 비교
     */
    private void checkAndDeleteSavedTokens(User user) {
        Optional<List<RefreshToken>> savedTokens = refreshTokenRepository.findAllByUserOrderByCreatedAtAsc(user);
        if (savedTokens.isPresent() && MAX_REFRESH_TOKEN_SAVED <= savedTokens.get().size()) {
            int deletedCount = refreshTokenRepository.deleteExpiredTokensByUser(user, LocalDateTime.now());

            if (deletedCount == 0) {
                refreshTokenRepository.delete(savedTokens.get().getFirst());
            }
        }
    }

    private ResponseCookie putRefreshTokenInCookie(String token, LocalDateTime expireAt) {
        return ResponseCookie.from(REFRESH_TOKEN_COOKIE, token)
                .httpOnly(true)
                .secure(true)
                .path("/")
                .maxAge(Duration.between(LocalDateTime.now(), expireAt).toSeconds())    // sec 단위이므로 현재 시간부터 만료일시까지 초단위 계산
                .sameSite("Strict")
                .build();
    }
}
