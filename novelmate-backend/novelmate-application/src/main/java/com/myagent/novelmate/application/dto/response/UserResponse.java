package com.myagent.novelmate.application.dto.response;

import com.myagent.novelmate.domain.user.User;

import java.time.Instant;

public record UserResponse(
    Long id,
    String username,
    String email,
    String nickname,
    String avatar,
    Boolean active,
    Instant createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getNickname(),
            user.getAvatar(),
            user.getActive(),
            user.getCreatedAt()
        );
    }
}