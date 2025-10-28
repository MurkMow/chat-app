package com.example.demo.controller;

import com.example.demo.model.Message;
import com.example.demo.model.MessageRequest;
import com.example.demo.model.User1;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Контроллер для работы со страницой chat.html
 */
@Controller
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    /**
     *
     * @param currentUsername
     * @param request
     * @param model
     * @return
     */
    @GetMapping("/chat")
    public String showChatPage(@SessionAttribute("currentUser") String currentUsername, HttpServletRequest request, Model model) {
        logger.info("{}", currentUsername);

        String ipAddress = request.getRemoteAddr();
        model.addAttribute("clientIP", ipAddress);

        User1 currentUser = userRepository.findByUsername(currentUsername);
        List<User1> users = userRepository.findAll();
        List<User1> filteredUsers = users.stream()
                .filter(user -> !user.equals(currentUser))
                .collect(Collectors.toList());

        logger.info("{}", filteredUsers);

        List<Message> messages = messageRepository.findByReceiver(currentUser);
        logger.info("{}: {}", currentUsername, messages);

        model.addAttribute("users", filteredUsers);
        model.addAttribute("messages", messages);
        model.addAttribute("currentUser", currentUsername);

        return "chat";
    }


    /**
     * Обрабатывает отправку нового сообщения от текущего пользователя к получателю.
     * @param messageRequest объект, содержащий информацию о сообщении (получатель и содержание)
     * @param senderUsername имя отправителя, извлекаемое из сессионных атрибутов
     */


    @PostMapping("/sendMessage")
    public String sendMessage(
            @RequestBody MessageRequest messageRequest,
            @SessionAttribute("currentUser") String senderUsername) {



        User1 sender = userRepository.findByUsername(senderUsername);
        if (sender == null) {
            logger.error("Sender not found: {}", senderUsername);
            return "redirect:/chat";
        }

        User1 receiver = userRepository.findByUsername(messageRequest.getReceiver());
        if (receiver == null) {
            logger.error("Receiver not found: {}", messageRequest.getReceiver());
            return "redirect:/chat";
        }

        Message message = new Message();
        message.setSenderUser(sender);
        message.setReceiver(receiver);
        message.setContent(messageRequest.getContent());
        message.setTimestamp(LocalDateTime.now());

      

        messageRepository.save(message);

        return "redirect:/chat";
    }

    /**
     * Обрабатывает выход пользователя из системы и завершение текущей сессии.
     *
     * @param session объект сессии
     */

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }























}