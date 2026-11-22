package com.noname.forum.dto.user;

import java.time.LocalDate;
import java.util.Set;

import com.noname.forum.entity.User;
import com.noname.forum.entity.UserRole;

public record UserDetailsResponse(
    Long id,
    String username,
    String email,
    String name,
    String lastname,
    LocalDate bornIs,
    String phone,
    Boolean isActive,
    String description,
    Set<UserRole> userRole
) {
    public static UserDetailsResponse from(User user) {
        return new UserDetailsResponse(            
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getName(),
            user.getLastname(),
            user.getBornIs(),
            user.getPhone(),
            user.getIsActive(),
            user.getDescription(),
            user.getUserRole()
        );
    }

    public UserDetailsResponse{
        userRole = userRole == null ? Set.of() : Set.copyOf(userRole);
    }

    public UserDetailsResponse withRoles (Set<UserRole>role){
        return new UserDetailsResponse(id, username, email, name, lastname, bornIs, phone, isActive, description, role);
    }
} 