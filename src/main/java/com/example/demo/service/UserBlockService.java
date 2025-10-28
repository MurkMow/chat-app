package com.example.demo.service;

import com.example.demo.model.UserBlock;
import com.example.demo.repository.UserBlockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

@Service
public class UserBlockService {

    @Autowired
    private UserBlockRepository userBlockRepository;

    @Transactional
    public void blockUser(Long blockerUserId, Long blockedUserId) {

        System.out.println("Attempting to block user " + blockedUserId + " by " + blockerUserId);

        if (!userBlockRepository. existsByBlockedUserIdAndBlockerUserId(blockedUserId, blockerUserId)) {
            userBlockRepository.save(new UserBlock(blockerUserId, blockedUserId));
            System.out.println("User " + blockedUserId + " blocked by " + blockerUserId);
        }

        if (!userBlockRepository. existsByBlockedUserIdAndBlockerUserId(blockerUserId, blockedUserId)) {
            userBlockRepository.save(new UserBlock(blockedUserId, blockerUserId));
            System.out.println("User " + blockerUserId + " blocked by " + blockedUserId);
        }
    }


    @Transactional
    public void unblockUser(Long blockerUserId, Long blockedUserId) {

        if (userBlockRepository. existsByBlockedUserIdAndBlockerUserId(blockedUserId, blockerUserId)) {
            userBlockRepository.deleteByBlockedUserIdAndBlockerUserId(blockedUserId, blockerUserId);
        }
        if (userBlockRepository. existsByBlockedUserIdAndBlockerUserId(blockerUserId, blockedUserId)) {
            userBlockRepository.deleteByBlockedUserIdAndBlockerUserId(blockerUserId, blockedUserId);
        }
    }


    public boolean isUserBlocked(Long blockerUserId, Long blockedUserId) {
        return userBlockRepository. existsByBlockedUserIdAndBlockerUserId(blockedUserId, blockerUserId);
    }

}

