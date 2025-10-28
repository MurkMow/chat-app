package com.example.demo.oauth;

import com.example.demo.model.User1;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final HttpSession session;
    private static final Logger log = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oauth2User.getAttributes();

        log.debug("\uD83D\uDD10 OAuth2 login via: {}", registrationId);
        log.debug("\uD83D\uDCE6 Attributes: {}", attributes);

        String email = null;
        String name = null;

        try {
            switch (registrationId) {
                case "google" -> {
                    email = (String) attributes.get("email");
                    name = (String) attributes.get("name");
                }
                case "yandex" -> {
                    email = (String) attributes.get("default_email");
                    name = (String) attributes.get("real_name");
                }
                case "github" -> {
                    name = (String) attributes.get("login");
                    email = (String) attributes.get("email");

                }
                case "discord" -> {
                    email = (String) attributes.get("email");
                    name = (String) attributes.get("username");
                }
                default -> log.warn("\u26A0\uFE0F Unknown OAuth2 provider: {}", registrationId);
            }

            String username = email != null ? email : (name != null ? name : "unknown");
            log.info("\uD83D\uDC64 OAuth2 user resolved as username: {}", username);

            if (!userRepository.existsByUsername(username)) {
                User1 newUser = new User1();
                newUser.setUsername(username);
                newUser.setEmail(email != null ? email : "");
                newUser.setFirstName(name != null ? name : "OAuth");
                newUser.setLastName("User");
                newUser.setPassword("");
                userRepository.save(newUser);
                log.info("Новый пользователь создан: {}", username);
            } else {
                log.info("Пользователь уже существует: {}", username);
            }

            session.setAttribute("currentUser", username);
            return oauth2User;

        } catch (Exception e) {
            log.error("Ошибка в обработке OAuth2 пользователя: {}", e.getMessage(), e);
            throw e;
        }
    }
}
