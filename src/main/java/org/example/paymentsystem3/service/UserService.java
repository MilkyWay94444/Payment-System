package org.example.paymentsystem3.service;

import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.model.entity.UserEntity;
import org.example.paymentsystem3.model.enums.UserRole;
import org.example.paymentsystem3.model.enums.UserStatus;
import org.example.paymentsystem3.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserEntity findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public UserEntity findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    @Transactional(readOnly = true)
    public Optional<UserEntity> findByUserIdentifier(String userIdentifier) {
        return userRepository.findByUserIdentifier(userIdentifier);
    }

    @Transactional(readOnly = true)
    public List<UserEntity> findByStatus(UserStatus status) {
        return userRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public UserEntity create(String username, String password, UserRole role, String userIdentifier) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists: " + username);
        }
        
        if (userIdentifier != null && userRepository.existsByUserIdentifier(userIdentifier)) {
            throw new RuntimeException("User identifier already exists: " + userIdentifier);
        }

        UserEntity user = UserEntity.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .status(UserStatus.ACTIVE)
                .registrationDate(LocalDate.now())
                .userIdentifier(userIdentifier)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public UserEntity update(Long id, String username, String password, UserRole role, UserStatus status) {
        UserEntity user = findById(id);
        
        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists: " + username);
        }

        user.setUsername(username);
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        user.setRole(role);
        user.setStatus(status);

        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        UserEntity user = findById(id);
        userRepository.delete(user);
    }

    @Transactional
    public void updateLastLoginDate(String username) {
        UserEntity user = findByUsername(username);
        user.setLastLoginDate(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void changeStatus(Long id, UserStatus status) {
        UserEntity user = findById(id);
        user.setStatus(status);
        userRepository.save(user);
    }
}