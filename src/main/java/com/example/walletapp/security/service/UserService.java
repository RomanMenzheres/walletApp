package com.example.walletapp.security.service;

import com.example.walletapp.security.model.User;
import java.util.Optional;

public interface UserService {
    Optional<User> findByEmail(String email);

    User getByEmail(String email);

    User save(User user);
}
