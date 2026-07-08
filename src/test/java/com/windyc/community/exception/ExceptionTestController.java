package com.windyc.community.exception;

import com.windyc.community.common.exception.BusinessException;
import com.windyc.community.common.exception.CommonErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/test/exception")
public class ExceptionTestController {

    @GetMapping("/business")
    public void throwBusinessException() {
        throw new BusinessException(CommonErrorCode.INVALID_FILE_NAME);
    }

    @GetMapping("/business-info")
    public void throwBusinessExceptionWithInfo() {
        throw new BusinessException(CommonErrorCode.MIME_TYPE_MISMATCH, "I am an information");
    }

    @PostMapping("/validation")
    public void throwValidationException(@Valid @RequestBody TestDto dto) {
        // @Vaild에서 자동으로 예외 발생
    }

    @GetMapping("/runtime")
    public void throwRuntimeException() {
        throw new RuntimeException("요건 몰랐지?");
    }

    // Validation 테스트를 위한 간단한 임시 DTO
    @Getter
    @Setter
    public static class TestDto {
        @NotBlank(message = "이름은 필수입니다.")
        private String name;

        @Email(message = "email 규칙을 위반했습니다.")
        private String email;
    }
}
