package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ChatRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @PostMapping("/{chatId}/sendMessage")
    public ResponseEntity<?> sendMessage(@PathVariable Long chatId,
                                         @RequestBody SendMessageRequest request,
                                         @SessionAttribute("currentUser") String currentUsername) {
        logger.info("Получен запрос на отправку сообщения от пользователя: {}", currentUsername);

        try {
            ChatMessage message = chatService.sendMessage(chatId, currentUsername, request.getContent());
            logger.info("Сообщение успешно отправлено: {}", message);
            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException e) {
            logger.error("Ошибка при отправке сообщения: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @GetMapping("/{chatId}/messages")
    public List<ChatMessage> getMessagesForChat(@PathVariable Long chatId) {
        return chatMessageRepository.findByChatIdOrderByTimestampAsc(chatId);
    }

    @GetMapping("/messages/group/{groupId}")
    public List<ChatMessage> getMessagesForGroup(@PathVariable Long groupId) {
        logger.info("Получен запрос на сообщения для группы с ID: {}", groupId);

        List<ChatMessage> messages = chatMessageRepository.findByChatIdOrderByTimestampAsc(groupId);

        if (messages.isEmpty()) {
            logger.warn("Нет сообщений для группы с ID: {}", groupId);
        }

        logger.info("Найдено сообщений: {}", messages.size());
        return messages;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createGroup(@RequestBody CreateGroupRequest request) {
        logger.info("Запрос на создание группы с участниками: {}", request.getParticipants());

        try {
            Chat chat = new Chat();

            chat.setName(request.getName());

            List<User1> participants = userRepository.findAllByUsernameIn(request.getParticipants());
            if (participants.isEmpty()) {
                logger.error("Участники группы не найдены: {}", request.getParticipants());
                return ResponseEntity.badRequest().body("Некоторые пользователи не найдены");
            }

            chat.setParticipants(participants);
            chat = chatRepository.save(chat);

            logger.info("Группа успешно создана: {}", chat);
            return ResponseEntity.ok(chat);
        } catch (Exception e) {
            logger.error("Ошибка при создании группы: {}", e.getMessage());
            return ResponseEntity.status(500).body("Ошибка при создании группы");
        }
    }


    @PostMapping("/{chatId}/leave")
    public ResponseEntity<?> leaveChat(@PathVariable Long chatId, Principal principal) {
        logger.info("Получен запрос на выход из чата с ID: {}", chatId);

        try {
            String username = principal.getName();
            logger.info("Пользователь: {}", username);

            User1 currentUser = userRepository.findByUsername(username);
            Chat chat = chatRepository.findById(chatId)
                    .orElseThrow(() -> new RuntimeException("Чат не найден"));

            if (chat.getParticipants().contains(currentUser)) {
                chat.getParticipants().remove(currentUser);
                chatRepository.save(chat);
                logger.info("Пользователь успешно вышел из чата: {}", username);
            } else {
                logger.warn("Пользователь не является участником чата: {}", username);
                return ResponseEntity.badRequest().body("Пользователь не является участником чата");
            }

            return ResponseEntity.ok("Вы успешно вышли из чата");
        } catch (Exception e) {
            logger.error("Ошибка при выходе из чата: {}", e.getMessage());
            return ResponseEntity.status(500).body("Ошибка при выходе из чата");
        }
    }





}
