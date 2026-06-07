package com.windyc.community.user;

import com.windyc.community.common.config.CacheHelper;
import com.windyc.community.common.exception.BusinessException;
import com.windyc.community.user.domain.User;
import com.windyc.community.user.dto.AvailabilityResponse;
import com.windyc.community.user.dto.EmailAvailabilityRequest;
import com.windyc.community.user.dto.SignupRequest;
import com.windyc.community.user.repository.UserRepository;
import com.windyc.community.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.*;


@ExtendWith(MockitoExtension.class)
class SignupServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CacheHelper cacheHelper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Cache emailCache;

    @Mock
    private Cache nicknameCache;

    private final String EMAIL = "test@example.com";
    private final String NICKNAME = "테스터";
    private final String PASSWORD = "password123!";
    private final String EMAIL_TOKEN = "email-uuid-token";
    private final String NICKNAME_TOKEN = "nickname-uuid-token";

    @Nested
    @DisplayName("회원가입 (signup) 테스트")
    class SignupTest {

        private SignupRequest signupRequest;

        @BeforeEach
        void setUp() {
            signupRequest = new SignupRequest(EMAIL, EMAIL_TOKEN, NICKNAME, NICKNAME_TOKEN, PASSWORD, null);

            // signup 호출 시 무조건 두 캐시 객체가 정상 반환되도록 기본 설정
            given(cacheHelper.getCache("emailReservation")).willReturn(emailCache);
            given(cacheHelper.getCache("nicknameReservation")).willReturn(nicknameCache);
        }

        @Test
        @DisplayName("성공: 유효한 토큰과 중복 없는 정보라면 회원가입이 완료되고 캐시가 삭제된다.")
        void signup_success() {
            // given
            given(emailCache.get(EMAIL_TOKEN, String.class)).willReturn(EMAIL_TOKEN);
            given(nicknameCache.get(NICKNAME_TOKEN, String.class)).willReturn(NICKNAME_TOKEN);
            given(passwordEncoder.encode(PASSWORD)).willReturn("encodedPassword");

            // when
            userService.signup(signupRequest);

            // then
            verify(userRepository, times(1)).save(any(User.class));
            verify(emailCache, times(1)).evict(EMAIL);
            verify(nicknameCache, times(1)).evict(NICKNAME);
        }

        @Test
        @DisplayName("실패: 이메일 토큰이 캐시에 없거나 불일치하면 INVALID_EMAIL_TOKEN 예외를 던진다.")
        void signup_fail_invalid_email_token() {
            // given
            given(emailCache.get(EMAIL_TOKEN, String.class)).willReturn(null); // 만료된 상황 가정

            // when & then
            assertThatThrownBy(() -> userService.signup(signupRequest))
                    .isInstanceOf(BusinessException.class);

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("실패: DB 정합성오류(DataIntegrityViolation) 발생 시, 이메일이 중복 상태라면 DUPLICATE_EMAIL 예외를 던진다.")
        void signup_fail_db_duplicate_email() {
            // given
            given(emailCache.get(EMAIL_TOKEN, String.class)).willReturn(EMAIL_TOKEN);
            given(nicknameCache.get(NICKNAME_TOKEN, String.class)).willReturn(NICKNAME_TOKEN);
            given(passwordEncoder.encode(PASSWORD)).willReturn("encodedPassword");

            // DB 저장 시 unique 제약 조건 위반 예외 강제 발생
            given(userRepository.save(any(User.class))).willThrow(DataIntegrityViolationException.class);
            given(userRepository.existsByEmail(EMAIL)).willReturn(true); // 이메일 중복 시뮬레이션

            // when & then
            assertThatThrownBy(() -> userService.signup(signupRequest))
                    .isInstanceOf(BusinessException.class);

            verify(emailCache, never()).evict(any()); // 에러 발생 시 캐시가 지워지지 않아야 함
        }
    }

    @Nested
    @DisplayName("이메일 중복 확인 및 선점 (checkAndReserveEmail) 테스트")
    class EmailReserveTest {

        private EmailAvailabilityRequest request;

        @BeforeEach
        void setUp() {
            request = new EmailAvailabilityRequest();
            request.setEmail(EMAIL);
        }

        @Test
        @DisplayName("성공: DB에 이메일이 없고 캐시 선점도 없다면 true를 반환한다.")
        void reserve_email_success() {
            // given
            given(userRepository.existsByEmail(EMAIL)).willReturn(false);
            given(cacheHelper.getCache(anyString())).willReturn(emailCache);
            given(emailCache.putIfAbsent(eq(EMAIL), anyString())).willReturn(null); // 선점 성공

            // when
            AvailabilityResponse response = userService.checkAndReserveEmail(request);

            // then
            assertThat(response.isAvailability()).isTrue();
            assertThat(response.getResource()).isEqualTo(EMAIL);
            assertThat(response.getReservationToken()).isNotNull();
        }

        @Test
        @DisplayName("실패: DB에 이미 이메일이 존재하면 이용 불가능(false)을 반환한다.")
        void reserve_email_fail_db_duplicate() {
            // given
            given(userRepository.existsByEmail(EMAIL)).willReturn(true);

            // when
            AvailabilityResponse response = userService.checkAndReserveEmail(request);

            // then
            assertThat(response.isAvailability()).isFalse();
            verify(cacheHelper, never()).getCache(anyString()); // 캐시 근처에도 가면 안 됨
        }

        @Test
        @DisplayName("실패: 찰나의 순간에 다른 스레드가 먼저 캐시를 선점했다면 이용 불가능(false)을 반환한다.")
        void reserve_email_fail_cache_occupied() {
            // given
            given(userRepository.existsByEmail(EMAIL)).willReturn(false);
            given(cacheHelper.getCache(anyString())).willReturn(emailCache);

            // 다른 스레드가 선점한 가짜 토큰 래퍼 반환 설정
            Cache.ValueWrapper mockWrapper = mock(Cache.ValueWrapper.class);
            given(emailCache.putIfAbsent(eq(EMAIL), anyString())).willReturn(mockWrapper);

            // when
            AvailabilityResponse response = userService.checkAndReserveEmail(request);

            // then
            assertThat(response.isAvailability()).isFalse();
        }
    }

}
