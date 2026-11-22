package com.noname.forum.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.noname.forum.dto.user.UserDetailsResponse;
import com.noname.forum.dto.user.UserRequestUpdate;
import com.noname.forum.dto.user.UserSummeryResponse;

import jakarta.validation.Valid;

@RequestMapping("/users")
public interface  UserApi {
    
    @GetMapping
    public ResponseEntity<List<UserSummeryResponse>> getAll();

    @GetMapping("/{id}")
    public ResponseEntity<UserSummeryResponse> getUserSummary(@PathVariable Long id);

    @GetMapping("/profile")
    public ResponseEntity<UserDetailsResponse> getUserProfile (@AuthenticationPrincipal long requesterId);

    @PutMapping
    public ResponseEntity<UserSummeryResponse> update(@AuthenticationPrincipal Long userId, @RequestBody @Valid  UserRequestUpdate updateDTO);

    @DeleteMapping
    public ResponseEntity<?> remove(@AuthenticationPrincipal Long userId);

    @GetMapping("/admin/{id}")
    public ResponseEntity<UserDetailsResponse> getAdmin(@PathVariable Long userId);

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> removeAdmin(@PathVariable Long userId);
}
