package com.windyc.community.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest(
        @NotBlank(message = "{NotBlank}")
        @Email(message = "{Email}")
        @Size(min = 10, max = 255, message = "{Size}")
        String email,

        @NotBlank(message = "{NotBlank}")
        String password
) {
}
