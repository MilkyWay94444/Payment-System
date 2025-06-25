package org.example.paymentsystem3.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.paymentsystem3.mapper.UserMapper;
import org.example.paymentsystem3.model.dto.request.UserRequestDto;
import org.example.paymentsystem3.model.dto.response.UserResponseDto;
import org.example.paymentsystem3.model.dto.update.UserUpdateDto;
import org.example.paymentsystem3.model.entity.UserEntity;
import org.example.paymentsystem3.model.enums.UserStatus;
import org.example.paymentsystem3.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "User Management", description = "API для управления пользователями (только для админов)")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        UserEntity user = userService.findById(id);
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }

    @GetMapping("/username/{username}")
    @Operation(summary = "Получить пользователя по имени пользователя")
    public ResponseEntity<UserResponseDto> getUserByUsername(@PathVariable String username) {
        UserEntity user = userService.findByUsername(username);
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<UserEntity> users = userService.findAll();
        return ResponseEntity.ok(userMapper.toResponseDtoList(users));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Получить пользователей по статусу")
    public ResponseEntity<List<UserResponseDto>> getUsersByStatus(@PathVariable UserStatus status) {
        List<UserEntity> users = userService.findByStatus(status);
        return ResponseEntity.ok(userMapper.toResponseDtoList(users));
    }
    
    @PostMapping
    @Operation(summary = "Создать нового пользователя")
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRequestDto requestDto) {
        UserEntity user = userService.create(
                requestDto.getUsername(),
                requestDto.getPassword(),
                requestDto.getRole(),
                requestDto.getUserIdentifier()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponseDto(user));
    }

    @PutMapping
    @Operation(summary = "Обновить данные пользователя")
    public ResponseEntity<UserResponseDto> updateUser(@Valid @RequestBody UserUpdateDto updateDto) {
        UserEntity user = userService.update(
                updateDto.getId(),
                updateDto.getUsername(),
                updateDto.getPassword(),
                updateDto.getRole(),
                updateDto.getStatus()
        );
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Активировать пользователя")
    public ResponseEntity<UserResponseDto> activateUser(@PathVariable Long id) {
        userService.changeStatus(id, UserStatus.ACTIVE);
        UserEntity user = userService.findById(id);
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }

    @PutMapping("/{id}/disable")
    @Operation(summary = "Деактивировать пользователя")
    public ResponseEntity<UserResponseDto> disableUser(@PathVariable Long id) {
        userService.changeStatus(id, UserStatus.DISABLED);
        UserEntity user = userService.findById(id);
        return ResponseEntity.ok(userMapper.toResponseDto(user));
    }
}