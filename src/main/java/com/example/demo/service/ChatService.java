package com.example.demo.service;

import com.example.demo.model.Chat;
import com.example.demo.model.ChatMessage;
import com.example.demo.model.User1;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ChatRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    public ChatMessage sendMessage(Long chatId, String senderUsername, String content) {
        logger.info("Попытка отправить сообщение в чат с id: {} от пользователя: {}", chatId, senderUsername);

        User1 sender = userRepository.findByUsername(senderUsername);
        if (sender == null) {
            logger.error("Пользователь с именем {} не найден", senderUsername);
            throw new IllegalArgumentException("Пользователь не найден");
        }

        Chat chat = chatRepository.findById(chatId).orElseThrow(() -> {
            logger.error("Чат с id {} не найден", chatId);
            return new IllegalArgumentException("Чат не найден");
        });

        ChatMessage message = new ChatMessage();
        message.setChat(chat);
        message.setSenderUser(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());

        logger.info("Сообщение отправлено: {}", message);

        return chatMessageRepository.save(message);
    }

}
