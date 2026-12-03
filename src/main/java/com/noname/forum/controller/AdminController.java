package com.noname.forum.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.noname.forum.dto.user.UserDetailsResponse;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/users")
public class AdminController implements AdminApi{

    private final AdminService adminService;
    
    @Override
    @PreAuthorize("hasRole('ADMIN')") 
    @DeleteMapping("/{userId}")
    public ResponseEntity<?> remove(@PathVariable Long userId){
        adminService.delete(userId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{userId}")
    public ResponseEntity<UserDetailsResponse> getAdmin(@PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.OK).body(adminService.getUserDetails(userId));
    }

    @Override
    @PostMapping("/assignAdmin/{userId}")
    @PreAuthorize("hasRole('ADMIN')")   
    public ResponseEntity<UserSummeryResponse> assignAdmin(@PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.OK).body(adminService.assignAdmin(userId));
    }

    @Override
    @PostMapping("/assignEditor/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummeryResponse> assignEditor(@PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.OK).body(adminService.assignEditor(userId));
    }

    @Override
    @PostMapping("/dismissEditor/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserSummeryResponse> dismissEditor(@PathVariable Long userId) {
        return ResponseEntity.status(HttpStatus.OK).body(adminService.dismissEditor(userId));
    }
}
