package com.windyc.community.user.controller;

import com.windyc.community.user.dto.AvailabilityResponse;
import com.windyc.community.user.dto.EmailAvailabilityRequest;
import com.windyc.community.user.dto.NicknameAvailabilityRequest;
import com.windyc.community.user.dto.SignupRequest;
import com.windyc.community.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("v1/users")
@RequiredArgsConstructor
@RestController
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<Void> signup(@RequestBody @Valid SignupRequest request) {
        userService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/nickname/availabillity")
    public ResponseEntity<AvailabilityResponse> reserveNickname(@Valid NicknameAvailabilityRequest request) {
        return ResponseEntity.ok(userService.checkAndReserveNickname(request));
    }

    @GetMapping("/email/availability")
    public ResponseEntity<AvailabilityResponse> reserveEmail(@Valid EmailAvailabilityRequest request) {
        return ResponseEntity.ok(userService.checkAndReserveEmail(request));
    }
}
