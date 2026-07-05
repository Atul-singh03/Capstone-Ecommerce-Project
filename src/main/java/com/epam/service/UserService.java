package com.epam.service;

import com.epam.enums.Role;
import com.epam.exception.InvalidInputException;
import com.epam.exception.UserNotFoundException;
import com.epam.model.User;
import com.epam.repository.UserRepository;
import com.epam.util.IdGenerator;
import com.epam.util.InputUtil;

import java.util.List;

/**
 * Business logic for user registration, authentication, and lookups.
 */
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username, String password, String email, Role role) {
        InputUtil.validateNotBlank(username, "Username");
        InputUtil.validateNotBlank(password, "Password");
        if (!InputUtil.isValidEmail(email)) {
            throw new InvalidInputException("Invalid email format: " + email);
        }
        if (userRepository.existsByUsername(username)) {
            throw new InvalidInputException("Username already taken: " + username);
        }
        String id = IdGenerator.nextUserId();
        User user = new User(id, username, password, email, role);
        return userRepository.save(user);
    }

    public User login(String username, String password) throws UserNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("No user found with username: " + username));
        if (!user.checkPassword(password)) {
            throw new InvalidInputException("Incorrect password.");
        }
        return user;
    }

    public User getById(String id) throws UserNotFoundException {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAllCustomers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.CUSTOMER)
                .toList();
    }
}
