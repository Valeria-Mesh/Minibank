package org.example.service;

import org.example.model.User;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class UserService {

    private Map<Integer, User> userMap;
    private int idCounter;

    public UserService() {

        userMap = new HashMap<>();
        idCounter = 1;
    }

    public User createUser(String login) {

        boolean exist = userMap.values().stream()
                .anyMatch(user -> user.getLogin().equals(login));
        if (exist) {
            throw new IllegalArgumentException("User with login %s already exists: ".formatted(login));
        }

        User user = new User(idCounter++, login);
        userMap.put(user.getId(), user);

        return user;
    }

    public List<User> getAllUsers() {
        return userMap.values().stream()
                .toList();
    }

    public Optional<User> findUserById(int id) {

        return Optional.ofNullable(userMap.get(id));
    }
}
