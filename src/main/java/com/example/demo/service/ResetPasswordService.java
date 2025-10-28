package com.example.demo.service;

import com.example.demo.model.User1;
import com.example.demo.repository.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ResetPasswordService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserRepository userRepository;

    public void sendResetLink(String userEmail, String appUrl) throws MessagingException {
        User1 user = userRepository.findByEmail(userEmail);
        if (user == null) {
            throw new IllegalArgumentException("Пользователь с таким email не найден");
        }

        String token = UUID.randomUUID().toString().trim();
        user.setToken(token);
        userRepository.save(user);

        String resetLink = appUrl + "/reset-password?token=" + token;
        sendEmail(userEmail, resetLink);
    }

    private void sendEmail(String to, String resetLink) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("mrdota25665@yandex.ru");
        helper.setTo(to);
        helper.setSubject("Сброс пароля");
        helper.setText("<p>Нажмите на ссылку ниже, чтобы сбросить пароль:</p>"
                + "<p><a href=\"" + resetLink + "\">Сбросить пароль</a></p>", true);

        mailSender.send(message);
    }
}
