package com.windyc.community.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmailAvailabilityRequest {

    @NotBlank(message = "필수값")
    @Email(message = "올바르지 않은 이메일 형식")
    @Size(min = 10, max = 255, message = "10자 이상, 255자 이하")
    private String email;
}
