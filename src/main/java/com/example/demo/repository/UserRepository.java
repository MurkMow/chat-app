package com.example.demo.repository;

import com.example.demo.model.User1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User1, Long> {
    User1 findByUsername(String username);
    List<User1> findByUsernameIn(List<String> usernames);

    List<User1> findAllByUsernameIn(List<String> usernames);

    boolean existsByEmail(String email);

    User1 findByEmail(String email);

    User1 findByToken(String token);

    boolean existsByUsername(String username);
}
