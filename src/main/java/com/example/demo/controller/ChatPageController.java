package com.example.demo.controller;

import com.example.demo.model.Chat;
import com.example.demo.model.ChatMessage;
import com.example.demo.model.User1;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ChatRepository;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/chats")
public class ChatPageController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @GetMapping("/chat")
    public String getChatPage(@SessionAttribute("currentUser") String currentUsername, Model model) {
        User1 currentUser = userRepository.findByUsername(currentUsername);
        if (currentUser == null) {
            model.addAttribute("error", "Пользователь не найден.");
            return "error";
        }

        List<User1> users = userRepository.findAll()
                .stream()
                .filter(user -> !user.getUsername().equals(currentUsername))
                .collect(Collectors.toList());

        model.addAttribute("users", users);
        model.addAttribute("currentUser", currentUsername);



        return "chat";
    }

    @GetMapping("/GroupChat")
    public String getGroupChatPage(@SessionAttribute("currentUser") String currentUsername, Model model) {
        User1 currentUser = userRepository.findByUsername(currentUsername);
        if (currentUser == null) {
            model.addAttribute("error", "Пользователь не найден.");
            return "error";
        }

        List<Chat> allChats = chatRepository.findAll();
        List<Chat> filteredChats = allChats.stream()
                .filter(chat -> chat.getParticipants().stream()
                        .anyMatch(user -> user.getUsername().equals(currentUsername)))
                .collect(Collectors.toList());

        model.addAttribute("groups", filteredChats);
        model.addAttribute("currentUser", currentUser);
        return "GroupChat";
    }

    @PostMapping("/leave/{chatId}")
    public String leaveChat(@PathVariable Long chatId, @SessionAttribute("currentUser") String currentUsername, Model model) {

        User1 currentUser = userRepository.findByUsername(currentUsername);
        if (currentUser == null) {
            model.addAttribute("error", "Пользователь не найден.");
            return "error";
        }

        Chat chat = chatRepository.findById(chatId).orElse(null);
        if (chat == null) {
            model.addAttribute("error", "Чат не найден.");
            return "error";
        }

        chat.getParticipants().removeIf(user -> user.getUsername().equals(currentUsername));

        chatRepository.save(chat);

        return "redirect:/chats/GroupChat";
    }

    @GetMapping("/downloadChatHistory")
    public void downloadChatHistory(@RequestParam Long chatId, HttpServletResponse response) throws IOException {
        Chat chat = chatRepository.findById(chatId).orElse(null);
        if (chat == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Чат не найден");
            return;
        }

        List<ChatMessage> messages = chatMessageRepository.findByChatIdOrderByTimestampAsc(chatId);

        response.setContentType("text/plain;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=chat_" + chatId + ".txt");

        try (PrintWriter writer = response.getWriter()) {
            for (ChatMessage msg : messages) {
                String sender = msg.getSenderUser() != null ? msg.getSenderUser().getUsername() : "Неизвестно";
                writer.println(sender + " [" + msg.getTimestamp() + "]: " + msg.getContent());
            }
        }
    }

    @GetMapping("/downloadChatHistoryWithinPeriod")
    public void downloadChatHistoryWithinPeriod(@RequestParam Long chatId,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                                HttpServletResponse response) throws IOException {
        Chat chat = chatRepository.findById(chatId).orElse(null);
        if (chat == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Чат не найден");
            return;
        }

        List<ChatMessage> messages = chatMessageRepository.findByChatIdOrderByTimestampAsc(chatId)
                .stream()
                .filter(msg -> !msg.getTimestamp().isBefore(startDate) && !msg.getTimestamp().isAfter(endDate))
                .collect(Collectors.toList());

        response.setContentType("text/plain;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=chat_" + chatId + "_period.txt");

        try (PrintWriter writer = response.getWriter()) {
            for (ChatMessage msg : messages) {
                String sender = msg.getSenderUser() != null ? msg.getSenderUser().getUsername() : "Неизвестно";
                writer.println(sender + " [" + msg.getTimestamp() + "]: " + msg.getContent());
            }
        }
    }
}