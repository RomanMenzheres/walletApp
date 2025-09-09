package com.example.walletapp.security.service;

import com.example.walletapp.security.dto.response.UserResponseDto;
import com.example.walletapp.security.dto.request.UserLoginRequestDto;
import com.example.walletapp.security.dto.response.UserLoginResponseDto;
import com.example.walletapp.security.dto.request.UserRegistrationRequestDto;
import com.example.walletapp.security.model.User;

public interface AuthenticationService {

    UserResponseDto register(UserRegistrationRequestDto requestDto);

    UserLoginResponseDto login(UserLoginRequestDto requestDto);

    User getCurrentAuthenticatedUser();
}
