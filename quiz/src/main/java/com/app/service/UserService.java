package com.app.service;

import com.app.dto.*;


import com.app.entity.User;

import com.app.mapper.UserMapper;
import com.app.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponseDTO registerStudent(UserRegisterDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User saved = userRepository.save(userMapper.toEntity(dto));
        return userMapper.toResponseDTO(saved);
    }

    public UserResponseDTO login(UserLoginDTO dto) {
        User user = userRepository.findByEmail(dto.email().trim().toLowerCase())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!user.getPassword().equals(dto.password())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return userMapper.toResponseDTO(user);
    }

    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id: " + id));
    }
}