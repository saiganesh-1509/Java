package com.app.mapper;

import com.app.dto.UserRegisterDTO;
import com.app.dto.UserResponseDTO;
import com.app.entity.User;
import com.app.entity.UserRole;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRegisterDTO dto) {
        User user = new User();
        user.setName(dto.name().trim());
        user.setEmail(dto.email().trim().toLowerCase());
        user.setPassword(dto.password()); // Replace with passwordEncoder.encode(...) when adding Spring Security
        user.setRole(UserRole.STUDENT);
        return user;
    }

    public UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
