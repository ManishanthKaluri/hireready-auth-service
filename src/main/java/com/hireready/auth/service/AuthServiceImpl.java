package com.hireready.auth.service;

import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hireready.auth.dto.LoginRequest;
import com.hireready.auth.dto.LoginResponse;
import com.hireready.auth.dto.RegisterRequest;
import com.hireready.auth.exception.BadRequestException;
import com.hireready.auth.exception.UnauthorizedException;
import com.hireready.auth.model.Role;
import com.hireready.auth.model.User;
import com.hireready.auth.model.UserStatus;
import com.hireready.auth.repository.RoleRepository;
import com.hireready.auth.repository.UserRepository;
import com.hireready.auth.security.JwtUtil;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterRequest request) {

        // 1. Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        // 2. Fetch default role
        Role candidateRole = roleRepository.findByName("ROLE_CANDIDATE")
                .orElseThrow(() -> new BadRequestException("Default role not found"));

        // 3. Create user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(UserStatus.ACTIVE)
                .roles(Set.of(candidateRole))
                .build();

        // 4. Save user
        userRepository.save(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        //find user by email
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new UnauthorizedException("Invalid Credentials"));

        //check account status
        if(user.getStatus() != UserStatus.ACTIVE){
            throw new UnauthorizedException("User account is not active");
        }

        //password verification is handled by Spring Security, so no need to implement here
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPassword());

        if (!passwordMatches) {
            throw new UnauthorizedException("Invalid Credentials");
        }
        // If we reach here, authentication is successful
        String token = jwtUtil.generateToken(user);
        return new LoginResponse(token, "Bearer");
    }
}
