package com.servicehub.api.web.dto;

import com.servicehub.api.domain.Role;
import com.servicehub.api.domain.UserAccount;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        String phone,
        String bio,
        String avatarUrl,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UserResponse from(UserAccount user) {
        return new UserResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                user.getPhone(), user.getBio(), user.getAvatarUrl(), user.isActive(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}
