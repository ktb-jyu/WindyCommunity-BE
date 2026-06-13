package com.windyc.community.auth.controller;

import com.windyc.community.auth.dto.LoginResponse;
import com.windyc.community.auth.dto.SignInRequest;
import com.windyc.community.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@RestController
public class AuthController {

    private final AuthService authService;

    @PostMapping
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody SignInRequest request, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.login(request, servletRequest, servletResponse));
    }
}
