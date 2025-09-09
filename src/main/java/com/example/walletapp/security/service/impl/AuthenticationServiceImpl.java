package com.example.walletapp.security.service.impl;

import com.example.walletapp.security.dto.request.UserLoginRequestDto;
import com.example.walletapp.security.dto.request.UserRegistrationRequestDto;
import com.example.walletapp.security.dto.response.UserLoginResponseDto;
import com.example.walletapp.security.dto.response.UserResponseDto;
import com.example.walletapp.security.exception.AuthenticationException;
import com.example.walletapp.security.jwt.JwtTokenProvider;
import com.example.walletapp.security.mapper.UserMapper;
import com.example.walletapp.security.model.Role;
import com.example.walletapp.security.model.User;
import com.example.walletapp.security.service.AuthenticationService;
import com.example.walletapp.security.service.UserService;
import com.example.walletapp.service.WalletService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponseDto register(UserRegistrationRequestDto requestDto) {
        Optional<User> byEmail = userService.findByEmail(requestDto.email());
        if (byEmail.isPresent()) {
            throw new AuthenticationException("This email is already taken");
        }
        User user = userMapper.toModel(requestDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(new Role(Role.RoleName.USER));

        User savedUser = userService.save(user);
        return userMapper.toDto(savedUser);
    }

    @Override
    public UserLoginResponseDto login(UserLoginRequestDto requestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        requestDto.email(),
                        requestDto.password()
                )
        );

        return new UserLoginResponseDto(jwtTokenProvider.createToken(requestDto.email(), authentication.getName()));
    }

    @Override
    public User getCurrentAuthenticatedUser() {
        return userService.getByEmail(SecurityContextHolder.getContext().getAuthentication().getName());
    }
}
