package com.example.demo.service;

import com.example.demo.model.Message;
import com.example.demo.model.User1;
import com.example.demo.repository.MessageRepository;
import com.example.demo.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class MessageService {

    private static final Logger logger = LoggerFactory.getLogger(MessageService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    public List<Message> getMessages(String senderUsername, String receiverUsername) {
        User1 sender = userRepository.findByUsername(senderUsername);
        if (sender == null) {
            logger.error("Sender not found: {}", senderUsername);
            throw new IllegalArgumentException("Sender not found");
        }

        User1 receiver = userRepository.findByUsername(receiverUsername);
        if (receiver == null) {
            logger.error("Receiver not found: {}", receiverUsername);
            throw new IllegalArgumentException("Receiver not found");
        }

        List<User1> senders = Arrays.asList(sender, receiver);
        List<User1> receivers = Arrays.asList(sender, receiver);

        return messageRepository.findBySenderUserInAndReceiverIn(senders, receivers);
    }

    @Transactional
    public Message sendMessage(String senderUsername, String receiverUsername, String content) {
        User1 sender = userRepository.findByUsername(senderUsername);
        if (sender == null) {
            logger.error("Sender not found: {}", senderUsername);
            throw new IllegalArgumentException("Sender not found");
        }

        User1 receiver = userRepository.findByUsername(receiverUsername);
        if (receiver == null) {
            logger.error("Receiver not found: {}", receiverUsername);
            throw new IllegalArgumentException("Receiver not found");
        }

        Message message = new Message();
        message.setReceiver(receiver);
        message.setSenderUser(sender);
        message.setContent(content);
        message.setTimestamp(LocalDateTime.now());
        logger.info("Saving message: {}", message);

        return messageRepository.save(message);
    }
}
