package com.noname.forum.dto.user;

import java.time.LocalDate;
import java.util.Set;

import com.noname.forum.entity.User;
import com.noname.forum.entity.UserRole;

public record UserSummeryResponse (
    Long id,
    String username,
    String name,
    String lastname,
    LocalDate bornIs,
    Boolean isActive,
    String description,
    Set<UserRole> userRole
) {
    public static UserSummeryResponse from(User user) {
        return new UserSummeryResponse(
            user.getId(),
            user.getUsername(),
            user.getName(),
            user.getLastname(),
            user.getBornIs(),
            user.getIsActive(),
            user.getDescription(),
            user.getUserRole()
        );
    }

    public UserSummeryResponse{
        userRole = userRole == null ? Set.of() : Set.copyOf(userRole);
    }

    public UserSummeryResponse withRoles (Set<UserRole>role){
        return new UserSummeryResponse(id, username, name, lastname, bornIs, isActive, description, role);
    }
} 