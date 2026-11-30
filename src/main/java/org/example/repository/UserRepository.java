package org.example.repository;

import org.example.model.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {
    private final Map<String, User> users = new ConcurrentHashMap<>();

    public User findById(String userId) {
        return users.get(userId);
    }

    public void save(User user) {
        users.put(user.getUserId(), user);
    }
}
