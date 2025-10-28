package com.example.demo.service;

import com.example.demo.model.RegistrationDTO;
import com.example.demo.model.User1;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Long getUserIdByUsername(String username) {
        User1 user = userRepository.findByUsername(username);
        return user != null ? user.getId() : null;
    }

    public void save(RegistrationDTO registrationDTO) {
        User1 user = new User1();

        logger.info("Пароль до шифрования: {}", registrationDTO.getPassword());

        String encodedPassword = passwordEncoder.encode(registrationDTO.getPassword());

        logger.info("Пароль после шифрования: {}", encodedPassword);

        user.setUsername(registrationDTO.getUsername());
        user.setPassword(encodedPassword);
        user.setFirstName(registrationDTO.getFirstName());
        user.setLastName(registrationDTO.getLastName());
        user.setEmail(registrationDTO.getEmail());

        userRepository.save(user);
        logger.info("Пользователь сохранён: {}", user.getUsername());
    }

    public List<User1> getAllUsers() {
        return userRepository.findAll();
    }
}
