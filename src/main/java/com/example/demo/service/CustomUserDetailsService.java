package com.example.demo.service;

import com.example.demo.model.User1;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.info("ПОПЫТКА АВТОРИЗАЦИИ: {}", username);

        logger.info("Попытка загрузки пользователя: {}", username);
        User1 user = userRepository.findByUsername(username);

        if (user == null) {
            logger.warn("Пользователь не найден: {}", username);
            throw new UsernameNotFoundException("User not found");
        }

        logger.info("Пользователь найден: {}", user.getUsername());
        logger.info("Пароль из базы данных: {}", user.getPassword());

        return new User(user.getUsername(), user.getPassword(), Collections.emptyList());
    }
}
