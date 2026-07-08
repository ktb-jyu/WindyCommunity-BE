package com.windyc.community.auth.controller;

import com.windyc.community.auth.dto.AccessTokenResponse;
import com.windyc.community.auth.dto.LoginResponse;
import com.windyc.community.auth.dto.SignInRequest;
import com.windyc.community.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static com.windyc.community.auth.service.AuthService.REFRESH_TOKEN_COOKIE;

@RequestMapping("/v1/auth")
@RequiredArgsConstructor
@RestController
public class AuthController {

    private final AuthService authService;

    @PostMapping
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody SignInRequest request,
                                               HttpServletRequest servletRequest,
                                               HttpServletResponse servletResponse) {
        LoginResponse response = authService.login(request, servletRequest, servletResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/reissue")
    public ResponseEntity<AccessTokenResponse> reissueToken(@CookieValue(name = REFRESH_TOKEN_COOKIE) String refreshToken,
                                                            HttpServletRequest servletRequest,
                                                            HttpServletResponse servletResponse) {
        AccessTokenResponse response = authService.reissueToken(refreshToken, servletRequest, servletResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
