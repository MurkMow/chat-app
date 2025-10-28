package com.example.demo.repository;

import com.example.demo.model.Message;
import com.example.demo.model.User1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByReceiver(User1 receiver);

    @Query("SELECT m FROM Message m WHERE (m.senderUser.username = :currentUser AND m.receiver.username = :receiver) OR (m.senderUser.username = :receiver AND m.receiver.username = :currentUser) ORDER BY m.timestamp ASC")
    List<Message> findChatHistory(String currentUser, String receiver);

    List<Message> findBySenderUserInAndReceiverIn(List<User1> senders, List<User1> receivers);


}

