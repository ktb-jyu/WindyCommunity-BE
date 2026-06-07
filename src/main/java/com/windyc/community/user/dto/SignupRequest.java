package com.windyc.community.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SignupRequest {

    @NotBlank(message = "필수값")
    @Email(message = "올바르지 않은 이메일 형식")
    @Size(min = 10, max = 255, message = "255자 이하")
    private String email;
    @NotBlank
    private String emailToken;

    @NotBlank(message = "필수값")
    @Pattern(regexp = "^[a-zA-Z가-힣ㄱ-ㅎ0-9]+$", message = "영문, 한글, 숫자만 허용")
    @Size(min = 2, max = 10, message = "2자 이상, 10자 이하")
    private String nickname;
    @NotBlank
    private String nicknameToken;

    @NotBlank(message = "필수값")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+~-]).+$",
            message = "영문, 숫자, 특수문자(!@#$%^&*()_+~-) 각 1개 이상 포함")
    @Pattern(regexp = "[a-zA-Z0-9!@#$%^&*()_+~-]*", message = "영문, 숫자, 특수문자(!@#$%^&*()_+~-)만 허용")
    @Size(min = 8, max = 20, message = "8자 이상, 20자 이하")
    private String password;

    private String profileImageUrl;
}
