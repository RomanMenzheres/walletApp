package com.example.walletapp.security.controller;

import com.example.walletapp.security.dto.request.UserLoginRequestDto;
import com.example.walletapp.security.dto.request.UserRegistrationRequestDto;
import com.example.walletapp.security.dto.response.UserLoginResponseDto;
import com.example.walletapp.security.dto.response.UserResponseDto;
import com.example.walletapp.security.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    @PreAuthorize("permitAll()")
    public UserResponseDto register(@RequestBody @Valid UserRegistrationRequestDto requestDto) {
        return authenticationService.register(requestDto);
    }

    @GetMapping("/login")
    @PreAuthorize("permitAll()")
    public UserLoginResponseDto login(@RequestBody UserLoginRequestDto requestDto) {
        return authenticationService.login(requestDto);
    }
}
