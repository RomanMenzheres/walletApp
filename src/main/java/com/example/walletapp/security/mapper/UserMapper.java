package com.example.walletapp.security.mapper;

import com.example.walletapp.security.dto.request.UserRegistrationRequestDto;
import com.example.walletapp.security.dto.response.UserResponseDto;
import com.example.walletapp.security.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toModel(UserRegistrationRequestDto requestDto) {
        return User.builder()
                .email(requestDto.email())
                .firstName(requestDto.firstName())
                .lastName(requestDto.lastName())
                .password(requestDto.password())
                .build();
    }

    public UserResponseDto toDto(User user) {
        return UserResponseDto.builder()
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .id(user.getId())
                .build();
    }
}
