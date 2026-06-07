package com.windyc.community.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NicknameAvailabilityRequest {

    @NotBlank(message = "필수값")
    @Pattern(regexp = "^[a-zA-Z가-힣ㄱ-ㅎ0-9]*$", message = "영문, 한글, 숫자만 허용")
    @Size(min = 2, max = 10, message = "2자 이상, 10자 이하")
    private String nickname;
}
