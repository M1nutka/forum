package com.noname.forum.entity;

import org.springframework.security.core.GrantedAuthority;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum UserRole  implements GrantedAuthority{
    USER("USER"),
    EDITOR("EDITOR"),
    ADMIN("ADMIN");

    private final String vale;

    @Override
    public String getAuthority() {
        return vale;
    }
}
