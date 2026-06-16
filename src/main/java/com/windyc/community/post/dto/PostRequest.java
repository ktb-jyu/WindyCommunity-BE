package com.windyc.community.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PostRequest(
        @NotBlank(message = "{NotBlank}")
        @Size(min = 1, max = 26, message = "{Size}")
        String title,

        @NotBlank(message = "{NotBlank}")
        @Size(min = 1, max = 50000, message = "{Size}")
        String content,

        List<String> imageUrls
) {
}
