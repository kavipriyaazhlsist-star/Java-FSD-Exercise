package com.sist.usermanagement.service;

import com.sist.usermanagement.dto.UserRequestDto;
import com.sist.usermanagement.dto.UserResponseDto;
import com.sist.usermanagement.exception.ResourceNotFoundException;
import com.sist.usermanagement.model.User;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    private final Map<Long, User> store = new LinkedHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public UserService() {
        createUser(sample("Asha Nair", "asha@example.com", "USER", true));
        createUser(sample("Karthik Raj", "karthik@example.com", "ADMIN", true));
    }

    private UserRequestDto sample(String name, String email, String role, boolean active) {
        UserRequestDto dto = new UserRequestDto();
        dto.setName(name);
        dto.setEmail(email);
        dto.setRole(role);
        dto.setActive(active);
        return dto;
    }

    public List<UserResponseDto> getAllUsers() {
        return store.values().stream().map(this::toDto).toList();
    }

    public UserResponseDto getUserById(Long id) {
        return toDto(findOrThrow(id));
    }

    public UserResponseDto createUser(UserRequestDto dto) {
        Long id = idGenerator.getAndIncrement();
        User user = new User(id, dto.getName(), dto.getEmail(), dto.getRole(), dto.getActive() != null ? dto.getActive() : true);
        store.put(id, user);
        return toDto(user);
    }

    public UserResponseDto updateUser(Long id, UserRequestDto dto) {
        User existing = findOrThrow(id);
        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setRole(dto.getRole());
        if (dto.getActive() != null) {
            existing.setActive(dto.getActive());
        }
        return toDto(existing);
    }

    public void deleteUser(Long id) {
        findOrThrow(id);
        store.remove(id);
    }

    private User findOrThrow(Long id) {
        User user = store.get(id);
        if (user == null) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        return user;
    }

    private UserResponseDto toDto(User u) {
        return new UserResponseDto(u.getId(), u.getName(), u.getEmail(), u.getRole(), u.isActive());
    }
}
