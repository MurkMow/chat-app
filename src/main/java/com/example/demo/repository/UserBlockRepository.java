package com.example.demo.repository;

import com.example.demo.model.UserBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {

    boolean existsByBlockedUserIdAndBlockerUserId(Long blockedUserId, Long blockerUserId);

    void deleteByBlockedUserIdAndBlockerUserId(Long blockedUserId, Long blockerUserId);
}
