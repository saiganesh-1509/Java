package com.medslot.service;

import com.medslot.config.JwtUtil;
import com.medslot.dto.request.LoginRequest;
import com.medslot.dto.request.RegisterRequest;
import com.medslot.dto.response.AuthResponse;
import com.medslot.entity.DoctorProfile;
import com.medslot.entity.User;
import com.medslot.enums.Role;
import com.medslot.exception.InvalidActionException;
import com.medslot.repository.DoctorProfileRepository;
import com.medslot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final DoctorProfileRepository doctorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new InvalidActionException("Email is already registered");
        }

        if (request.role() == Role.ADMIN) {
            throw new InvalidActionException("Admin accounts cannot be self-registered");
        }

        if (request.role() == Role.DOCTOR) {
            if (request.specialization() == null || request.specialization().isBlank()) {
                throw new InvalidActionException("Specialization is required for doctor registration");
            }
            if (request.consultationFee() == null || request.consultationFee().compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidActionException("Consultation fee must be greater than 0 for doctor registration");
            }
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();

        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.DOCTOR) {
            DoctorProfile profile = DoctorProfile.builder()
                    .user(savedUser)
                    .specialization(request.specialization().trim())
                    .consultationFee(request.consultationFee())
                    .bio(request.bio())
                    .verified(false)
                    .build();
            doctorProfileRepository.save(profile);
        }

        String token = jwtUtil.generateToken(savedUser);
        return new AuthResponse(
                token,
                "Bearer",
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email().trim().toLowerCase(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new InvalidActionException("Invalid credentials"));

        String token = jwtUtil.generateToken(user);
        return new AuthResponse(
                token,
                "Bearer",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}