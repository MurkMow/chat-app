package com.example.demo.controller;

import com.example.demo.repository.UserBlockRepository;
import com.example.demo.service.UserBlockService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/block")
public class UserBlockController {

    @Autowired
    private UserBlockService userBlockService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserBlockRepository userBlockRepository;

    private static final Logger logger = LoggerFactory.getLogger(UserBlockController.class);

    @PostMapping("/block/{username}")
    public String blockUser(@PathVariable String username, @SessionAttribute("currentUser") String currentUser) {
        logger.info("Попытка заблокировать пользователя с именем: {}", username);

        Long blockerUserId = userService.getUserIdByUsername(currentUser);

        if (blockerUserId == null) {
            logger.error("Текущий пользователь с именем {} не найден", currentUser);
            return "Текущий пользователь не найден";
        }

        Long blockedUserId = userService.getUserIdByUsername(username);

        if (blockedUserId == null) {
            logger.error("Пользователь с именем {} не найден", username);
            return "Пользователь с таким именем не найден";
        }

        try {
            userBlockService.blockUser(blockerUserId, blockedUserId);
            logger.info("Пользователь с ID {} заблокировал пользователя с ID {}", blockerUserId, blockedUserId);
            return "Пользователь заблокирован";
        } catch (Exception e) {
            logger.error("Ошибка при блокировке пользователя с именем {}: {}", username, e.getMessage());
            return "Произошла ошибка при блокировке пользователя";
        }
    }

    @DeleteMapping("/unblock/{username}")
    public String unblockUser(@PathVariable String username, @SessionAttribute("currentUser") String currentUser) {
        logger.info("Попытка разблокировать пользователя с именем: {}", username);

        Long blockerUserId = userService.getUserIdByUsername(currentUser);

        if (blockerUserId == null) {
            logger.error("Текущий пользователь с именем {} не найден", currentUser);
            return "Текущий пользователь не найден";
        }

        Long blockedUserId = userService.getUserIdByUsername(username);

        if (blockedUserId == null) {
            logger.error("Пользователь с именем {} не найден", username);
            return "Пользователь с таким именем не найден";
        }

        try {
            userBlockService.unblockUser(blockerUserId, blockedUserId);
            logger.info("Пользователь с ID {} разблокировал пользователя с ID {}", blockerUserId, blockedUserId);
            return "Пользователь разблокирован";
        } catch (Exception e) {
            logger.error("Ошибка при разблокировке пользователя с именем {}: {}", username, e.getMessage());
            return "Произошла ошибка при разблокировке пользователя";
        }
    }

    @GetMapping("/status/{username}")
    public boolean isUserBlocked(@PathVariable String username, @SessionAttribute("currentUser") String currentUser) {

        Long blockerUserId = userService.getUserIdByUsername(currentUser);

        if (blockerUserId == null) {
            return false;
        }

        Long targetUserId = userService.getUserIdByUsername(username);

        if (targetUserId == null) {
            return false;
        }

        boolean userBlockedByTarget = userBlockRepository.existsByBlockedUserIdAndBlockerUserId(targetUserId, blockerUserId);
        boolean targetBlockedByUser = userBlockRepository.existsByBlockedUserIdAndBlockerUserId(blockerUserId, targetUserId);
        return userBlockedByTarget || targetBlockedByUser;
    }
}



