package com.example.libraryapi.controller;

import com.example.libraryapi.entity.User;
import com.example.libraryapi.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // GET semua user
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // POST user baru
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userRepository.save(user);
    }
}
