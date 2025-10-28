package com.example.demo.controller;

import com.example.demo.model.Message;
import com.example.demo.model.MessageRequest;
import com.example.demo.service.MessageService;
import com.example.demo.service.UserBlockService;
import com.example.demo.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * RestAPI контроллер, содержащий методы для отправки/получения сообщений.
 */

@RestController
@RequestMapping("/api/messages")
public class MessageApiController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private UserBlockService userBlockService;
    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    /**
     *
     * @param messageRequest DTO для передачи данных между формами
     * @param senderUsername имя текущего пользователя
     * @return
     */
    @PostMapping
    public ResponseEntity<?> sendMessage(@RequestBody MessageRequest messageRequest, @SessionAttribute("currentUser") String senderUsername) {

        Long receiverId = userService.getUserIdByUsername(messageRequest.getReceiver());
        Long senderId = userService.getUserIdByUsername(senderUsername);

        if (receiverId == null || senderId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Пользователь с указанным именем не найден.");
        }

        boolean isSenderBlockedByReceiver = userBlockService.isUserBlocked(receiverId, senderId);
        boolean isReceiverBlockedBySender = userBlockService.isUserBlocked(senderId, receiverId);


        if (isSenderBlockedByReceiver || isReceiverBlockedBySender) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Сообщение не может быть отправлено, так как один из пользователей заблокирован.");
        }

        Message message = messageService.sendMessage(senderUsername, messageRequest.getReceiver(), messageRequest.getContent());

        if (message == null) {
            return ResponseEntity.badRequest().body("Не удалось отправить сообщение.");
        }

        return ResponseEntity.ok(message);
    }


    /**
     *
     * @param receiver логин получателя
     * @param senderUsername само сообщение
     * @return
     */
    @GetMapping("/{receiver}")
    public List<Message> getMessages(@PathVariable String receiver, @SessionAttribute("currentUser") String senderUsername) {
        List<Message> messages = messageService.getMessages(senderUsername, receiver);
        logger.info("{}", messages);
        return messages;
    }
}



