package com.noname.forum.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.noname.forum.dto.user.UserDetailsResponse;
import com.noname.forum.dto.user.UserSummeryResponse;

@RequestMapping("/admin/users")
public interface AdminApi {

    @GetMapping("/{userId}")
    public ResponseEntity<UserDetailsResponse> getAdmin(@PathVariable Long userId);

    @PostMapping("/{userId}/assignAdmin")
    public ResponseEntity<UserSummeryResponse> assignAdmin(@PathVariable Long userId);

    @PostMapping("/{userId}/assignEditor")
    public ResponseEntity<UserSummeryResponse> assignEditor(@PathVariable Long userId);

    @PostMapping("/{userId}/dismissEditor")
    public ResponseEntity<UserSummeryResponse> dismissEditor(@PathVariable Long userId);

    @DeleteMapping("/{userId}")
    public ResponseEntity<?> remove(@PathVariable Long userId);
}
