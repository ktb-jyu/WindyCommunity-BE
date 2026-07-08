package com.windyc.community.user.service;

import com.windyc.community.common.config.CacheHelper;
import com.windyc.community.common.config.CacheType;
import com.windyc.community.common.exception.BusinessException;
import com.windyc.community.user.domain.Role;
import com.windyc.community.user.domain.User;
import com.windyc.community.user.dto.AvailabilityResponse;
import com.windyc.community.user.dto.EmailAvailabilityRequest;
import com.windyc.community.user.dto.NicknameAvailabilityRequest;
import com.windyc.community.user.dto.SignupRequest;
import com.windyc.community.user.exception.UserErrorCode;
import com.windyc.community.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.windyc.community.common.config.CacheType.EMAIL_RESERVATION;
import static com.windyc.community.common.config.CacheType.NICKNAME_RESERVATION;
import static com.windyc.community.user.exception.UserErrorCode.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CacheHelper cacheHelper;
    private final PasswordEncoder passwordEncoder;


    @Transactional
    public void signup(SignupRequest request) {
        Cache emailCache = cacheHelper.getCache(EMAIL_RESERVATION.getCacheName());
        Cache nicknameCache = cacheHelper.getCache(NICKNAME_RESERVATION.getCacheName());
        // 만료된 토큰이면 null 반환
        String cachedEmailToken = emailCache.get(request.getEmail(), String.class);
        String cachedNicknameToken = nicknameCache.get(request.getNickname(), String.class);

        if (cachedEmailToken == null || !cachedEmailToken.equals(request.getEmailToken())) {
            log.debug("이메일 토큰 불일치: {}, {}", cachedEmailToken, request.getEmailToken());
            throw new BusinessException(INVALID_EMAIL_TOKEN);
        }
        if (cachedNicknameToken == null || !cachedNicknameToken.equals(request.getNicknameToken())) {
            log.debug("닉네임 토큰 불일치: {}, {}", cachedNicknameToken, request.getNicknameToken());
            throw new BusinessException(INVALID_NICKNAME_TOKEN);
        }

        User user = User.builder()
                .role(Role.USER)
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nickname(request.getNickname())
                .build();
        try {
            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            if (isDuplicatedEmail(request.getEmail())) {
                throw new BusinessException(DUPLICATE_EMAIL);
            }
            if (isDuplicatedNickname(request.getNickname())) {
                throw new BusinessException(DUPLICATE_NICKNAME);
            }
            throw e;
        }
        emailCache.evict(request.getEmail());
        nicknameCache.evict(request.getNickname());
    }

    public User getUserByEmail(String email) {
        // 로그인 처리 과정에 탈퇴 요청이 수행되면 null이 될 수도 있음
        return userRepository.findByEmail(email).orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
    }

    public AvailabilityResponse checkAndReserveEmail(EmailAvailabilityRequest request) {
        String email = request.getEmail();

        if (isDuplicatedEmail(email)) {
            return AvailabilityResponse.builder().availability(false).build();
        }

        return reserveResource(email, EMAIL_RESERVATION, createReservationToken());
    }

    public AvailabilityResponse checkAndReserveNickname(NicknameAvailabilityRequest request) {
        String nickname = request.getNickname();

        if (isDuplicatedNickname(nickname)) {
            return AvailabilityResponse.builder().availability(false).build();
        }

        return reserveResource(nickname, NICKNAME_RESERVATION, createReservationToken());
    }

    private boolean isDuplicatedNickname(String nickname) {
        return userRepository.existsByNickname(nickname);
    }

    private boolean isDuplicatedEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    private String createReservationToken() {
        return UUID.randomUUID().toString();
    }

    private AvailabilityResponse reserveResource(String resource, CacheType cacheType, String token) {
        Cache cache = cacheHelper.getCache(cacheType.getCacheName());
        /*
           캐시에 동일한 key를 가진 리소스가 없는 경우: 토큰이 value로 저장되고 null 반환
           다른 Thread가 먼저 저장한 경우: 먼저 저장된 다른 Thread의 토큰 반환
         */
        Cache.ValueWrapper existValue = cache.putIfAbsent(resource, token);
        if (existValue != null) {
            return AvailabilityResponse.builder().availability(false).build();
        }

        return AvailabilityResponse.builder()
                .availability(true)
                .resource(resource)
                .reservationToken(token)
                // DB에 데이터 쓰기 작업 완료 전, 캐시 만료로 인한 UX 저하 방지를 위해 실제 TTL보다 짧게 응답
                .ttl(cacheType.getTtl() - 1)
                .timeUnit(cacheType.getTimeUnit())
                .build();
    }
}
