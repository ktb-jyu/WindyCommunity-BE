package com.windyc.community.user;

import com.windyc.community.auth.jwt.JwtAuthenticationFilter;
import com.windyc.community.common.exception.BusinessException;
import com.windyc.community.user.controller.UserController;
import com.windyc.community.user.dto.AvailabilityResponse;
import com.windyc.community.user.dto.EmailAvailabilityRequest;
import com.windyc.community.user.dto.NicknameAvailabilityRequest;
import com.windyc.community.user.dto.SignupRequest;
import com.windyc.community.user.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

import static com.windyc.community.user.exception.UserErrorCode.INVALID_EMAIL_TOKEN;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        ))
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // DTO 객체를 JSON 문사열로 변환하기 위함

    @MockitoBean
    private UserService userService; // 컨트롤러가 의존하는 서비스를 가짜 객체로 주입
    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    private final String EMAIL = "test@example.com";
    private final String NICKNAME = "테스터";
    private final String PASSWORD = "Password123!";
    private final String EMAIL_TOKEN = "email-token-123";
    private final String NICKNAME_TOKEN = "nickname-token-123";

    @Nested
    @DisplayName("회원가입 API (POST /v1/users) 테스트")
    class SignupApiTest {

        @Test
        @DisplayName("성공: 올바른 요청 데이터가 들어오면 201 Created를 반환한다.")
        void signup_success() throws Exception {
            // given
            SignupRequest request = new SignupRequest(EMAIL, EMAIL_TOKEN, NICKNAME, NICKNAME_TOKEN, PASSWORD, null);
            willDoNothing().given(userService).signup(any(SignupRequest.class));

            // when & then
            mockMvc.perform(post("/v1/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isCreated());
        }

        @Test
        @DisplayName("실패: 이메일 형식이 누락되거나 비밀번호가 유효하지 않으면 400 Bad Request를 반환한다.")
        void signup_fail_validation() throws Exception {
            // given: 유효하지 않은 패스워드 형식 및 이메일 누락
            SignupRequest invalidRequest = new SignupRequest("", EMAIL_TOKEN, NICKNAME, NICKNAME_TOKEN, "123", null);

            // when & then
            // 서비스 레이어로 넘어가기 전에 @Valid에서 400 에러 발생
            mockMvc.perform(post("/v1/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("실패: 토큰 만료 시 INVALID_EMAIL_TOKEN 응답을 반환한다.")
        void signup_fail_business_exception() throws Exception {
            // given
            SignupRequest request = new SignupRequest(EMAIL, EMAIL_TOKEN, NICKNAME, NICKNAME_TOKEN, PASSWORD, null);

            willThrow(new BusinessException(INVALID_EMAIL_TOKEN))
                    .given(userService).signup(any(SignupRequest.class));

            // when & then
            mockMvc.perform(post("/v1/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andDo(print())
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("이메일 선점 확인 API (GET /v1/users/email/availability) 테스트")
    class EmailAvailabilityApiTest {

        @Test
        @DisplayName("성공: 사용 가능한 이메일이면 availability=true와 발급된 토큰을 JSON으로 반환한다.")
        void email_available_success() throws Exception {
            // given
            AvailabilityResponse mockResponse = AvailabilityResponse.builder()
                    .availability(true)
                    .resource(EMAIL)
                    .reservationToken(EMAIL_TOKEN)
                    .ttl(4)
                    .timeUnit(TimeUnit.MINUTES)
                    .build();

            given(userService.checkAndReserveEmail(any(EmailAvailabilityRequest.class))).willReturn(mockResponse);

            // when & then
            mockMvc.perform(get("/v1/users/email/availability")
                            .param("email", EMAIL)) // @Valid Query Parameter 바인딩 테스트
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.availability").value(true))
                    .andExpect(jsonPath("$.resource").value(EMAIL))
                    .andExpect(jsonPath("$.reservationToken").value(EMAIL_TOKEN))
                    .andExpect(jsonPath("$.ttl").value(4));
        }

        @Test
        @DisplayName("성공: 중복되거나 이미 예약된 이메일이면 availability=false를 반환한다.")
        void email_not_available() throws Exception {
            // given
            AvailabilityResponse mockResponse = AvailabilityResponse.builder()
                    .availability(false)
                    .build();

            given(userService.checkAndReserveEmail(any(EmailAvailabilityRequest.class))).willReturn(mockResponse);

            // when & then
            mockMvc.perform(get("/v1/users/email/availability")
                            .param("email", EMAIL))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.availability").value(false))
                    .andExpect(jsonPath("$.reservationToken").isEmpty());
        }
    }

    @Nested
    @DisplayName("닉네임 검증 및 예약 API (GET /v1/users/nickname/availabillity) 테스트")
    class NicknameAvailabilityApiTest {

        @Test
        @DisplayName("성공: 닉네임 요청 파라미터가 유효하면 정상 응답을 반환한다.")
        void nickname_available_success() throws Exception {
            // given
            AvailabilityResponse mockResponse = AvailabilityResponse.builder()
                    .availability(true)
                    .resource(NICKNAME)
                    .reservationToken(NICKNAME_TOKEN)
                    .ttl(4)
                    .timeUnit(TimeUnit.MINUTES)
                    .build();

            given(userService.checkAndReserveNickname(any(NicknameAvailabilityRequest.class))).willReturn(mockResponse);

            // when & then
            mockMvc.perform(get("/v1/users/nickname/availabillity")
                            .param("nickname", NICKNAME))
                    .andDo(print())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.availability").value(true))
                    .andExpect(jsonPath("$.resource").value(NICKNAME));
        }
    }
}