package com.epam.repository;

import com.epam.model.User;

import java.util.*;

/**
 * In-memory repository for User entities.
 */
public class UserRepository {

    private final Map<String, User> usersById = new LinkedHashMap<>();

    public User save(User user) {
        usersById.put(user.getId(), user);
        return user;
    }

    public Optional<User> findById(String id) {
        return Optional.ofNullable(usersById.get(id));
    }

    public Optional<User> findByUsername(String username) {
        return usersById.values().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    public List<User> findAll() {
        return new ArrayList<>(usersById.values());
    }

    public boolean deleteById(String id) {
        return usersById.remove(id) != null;
    }
}
