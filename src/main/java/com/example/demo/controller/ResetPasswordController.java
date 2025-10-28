package com.example.demo.controller;

import com.example.demo.model.User1;
import com.example.demo.service.ResetPasswordService;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ResetPasswordController {

    private static final Logger logger = LoggerFactory.getLogger(ResetPasswordController.class);

    @Autowired
    private ResetPasswordService resetPasswordService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String userEmail, HttpServletRequest request, Model model) {
        logger.info("Получен запрос на восстановление пароля для email: {}", userEmail);

        try {
            resetPasswordService.sendResetLink(userEmail, getAppUrl(request));
            model.addAttribute("message", "Ссылка для сброса пароля отправлена на email");
            logger.info("Ссылка для сброса пароля отправлена на email: {}", userEmail);
        } catch (Exception e) {
            model.addAttribute("message", "Не удалось отправить email. Проверьте адрес.");
            logger.error("Ошибка при отправке ссылки для сброса пароля: {}", e.getMessage());
        }
        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam("token") String token, Model model) {
        logger.info("Получен токен из URL: {}", token);

        User1 user = userRepository.findByToken(token);

        if (user == null) {
            logger.error("Не удалось найти пользователя с токеном: {}", token);
            model.addAttribute("message", "Некорректная ссылка для сброса пароля");
            return "error";
        }

        logger.info("Токен найден в базе данных: {}", user.getToken());
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam("token") String token,
                                @RequestParam("password") String password,
                                @RequestParam("confirmPassword") String confirmPassword,
                                Model model) {

        logger.info("Попытка сброса пароля. Токен: {}", token);
        logger.info("Введённый пароль: {}", password);

        if (!password.equals(confirmPassword)) {
            logger.warn("Пароли не совпадают");
            model.addAttribute("message", "Пароли не совпадают");
            return "reset-password";
        }

        User1 user = userRepository.findByToken(token);
        if (user == null) {
            logger.error("Пользователь с токеном не найден: {}", token);
            model.addAttribute("message", "Некорректная ссылка для сброса пароля");
            return "error";
        }

        String encodedPassword = passwordEncoder.encode(password);
        logger.info("Зашифрованный пароль: {}", encodedPassword);

        user.setPassword(encodedPassword);
        user.setToken(null);

        userRepository.save(user);
        logger.info("Пароль успешно сохранён для пользователя: {}", user.getUsername());

        model.addAttribute("message", "Пароль успешно изменен");
        return "login";
    }

    private String getAppUrl(HttpServletRequest request) {
        return request.getRequestURL().toString().replace(request.getServletPath(), "");
    }
}
