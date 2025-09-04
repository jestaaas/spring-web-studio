package com.webstudio.web_studio_app.services;

import com.webstudio.web_studio_app.dtos.UserRegistrationDTO;
import com.webstudio.web_studio_app.entities.Role;
import com.webstudio.web_studio_app.entities.User;
import com.webstudio.web_studio_app.repositories.RoleRepository;
import com.webstudio.web_studio_app.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registerUser(UserRegistrationDTO registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        if (!registrationDto.getPassword().equals(registrationDto.getConfirmPassword())) {
            throw new RuntimeException("Пароли не совпадают");
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new RuntimeException("Роль USER не найдена. Пожалуйста, убедитесь, что роль USER существует в базе данных."));

        User user = User.builder()
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword()))
                .role(userRole)
                .build();

        userRepository.save(user);
    }
}