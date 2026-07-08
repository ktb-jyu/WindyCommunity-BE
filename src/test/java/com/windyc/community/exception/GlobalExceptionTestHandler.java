package com.windyc.community.exception;

import com.windyc.community.auth.jwt.JwtAuthenticationFilter;
import com.windyc.community.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ExceptionTestController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        ))
@Import(GlobalExceptionHandler.class)
public class GlobalExceptionTestHandler {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @Test
    @DisplayName("비즈니스 예외 발생 시 정의된 에러 코드와 메시지를 반환한다")
    void handleBusinessExceptionTest() throws Exception {
        mockMvc.perform(get("/test/exception/business"))
                .andExpect(status().isBadRequest()) // 본 요청은 404가 발생하도록 테스트 컨트롤러에 지정
                .andExpect(jsonPath("$.code").value("FILE-400-01"))
                .andExpect(jsonPath("$.message").value("원본 파일명이 유효하지 않습니다."));
    }

    @Test
    @DisplayName("비즈니스 예외 발생 시 추가 정보가 있다면 메시지에 추가하여 반환한다")
    void handleBusinessExceptionWithInfoTest() throws Exception {
        mockMvc.perform(get("/test/exception/business-info"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FILE-400-05"))
                .andExpect(jsonPath("$.message").value("(I am an information) 파일의 MIME 타입이 확장자와 일치하지 않습니다."));
    }

    @Test
    @DisplayName("유효성 검증(@Valid) 실패 시 필드별 에러 상세 목록을 반환한다")
    void handleValidationExceptionTest() throws Exception {
        // name 필드를 비워서(잘못된 요청) 전송
        String invalidJson = "{\"name\":\"\", \"email\":\"not-email-format\"}";

        mockMvc.perform(post("/test/exception/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("GLOBAL-400-01"))
                .andExpect(jsonPath("$.fieldErrors[*].field").value(hasItem("name")))
                .andExpect(jsonPath("$.fieldErrors[*].message").value(hasItem("이름은 필수입니다.")))
                .andExpect(jsonPath("$.fieldErrors[*].field").value(hasItem("email")))
                .andExpect(jsonPath("$.fieldErrors[*].message").value(hasItem("email 규칙을 위반했습니다.")));
    }

    @Test
    @DisplayName("글로벌 예외 발생 시 정의된 에러 코드와 메시지를 반환한다")
    void handleGlobalExceptionTest() throws Exception {
        // 컨트롤러에 정의하지 않은 요청 경로
        mockMvc.perform(get("/test/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GLOBAL-404-01"));
    }

    @Test
    @DisplayName("알 수 없는 런타임 예외 발생 시 글로벌 에러 코드를 반환한다")
    void handleExceptionTest() throws Exception {
        mockMvc.perform(get("/test/exception/runtime"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("GLOBAL-500-01"));
    }
}
