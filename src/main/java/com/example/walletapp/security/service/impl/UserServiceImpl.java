package com.example.walletapp.security.service.impl;

import com.example.walletapp.security.model.User;
import com.example.walletapp.security.repository.UserRepository;
import com.example.walletapp.security.service.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    @Override
    public User getByEmail(String email) {
        return findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found!"));
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }
}
