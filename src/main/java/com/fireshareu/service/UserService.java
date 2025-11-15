package com.fireshareu.service;

import com.fireshareu.dto.response.UserResponse;
import com.fireshareu.entity.User;
import com.fireshareu.exception.ResourceNotFoundException;
import com.fireshareu.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getCurrentUser(User user) {
        return mapToUserResponse(user);
    }

    public List<UserResponse> searchUsersByEmail(String email) {
        return userRepository.findAll().stream()
                .filter(u -> u.getEmail().toLowerCase().contains(email.toLowerCase()))
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
