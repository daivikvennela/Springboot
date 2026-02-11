package com.example.springboot.service;

import com.example.springboot.model.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    private final Map<Long, User> users = new HashMap<>();

    public Optional<User> getUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public User updateUser(Long id, User user) {
        user.setId(id);
        users.put(id, user);
        return user;
    }
}
