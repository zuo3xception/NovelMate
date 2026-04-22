package com.myagent.novelmate.infrastructure.security;

import com.myagent.novelmate.domain.user.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserPrincipal {

    private Long id;
    private String username;
    private UserRole role;

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}