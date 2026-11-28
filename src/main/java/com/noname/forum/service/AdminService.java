package com.noname.forum.service;

import org.springframework.stereotype.Service;

import com.noname.forum.dto.user.UserDetailsResponse;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.exception.UserNotFoundException;
import com.noname.forum.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserService userService;

    private final UserRepository userRepository;

    public void delete(Long userId) {
        userService.delete(userId);
    }

    public UserDetailsResponse getUserDetails(Long id) {
        return userService.getUserDetails(id);
    }

    public UserSummeryResponse assignAdmin(Long id){
        if (!userRepository.existsId(id)){
            throw new UserNotFoundException(id);
        }
        userRepository.assignAdmin(id);
        return userService.getUserSummary(id);
    }

    public UserSummeryResponse assignEditor(Long id){
        if (!userRepository.existsId(id)){
            throw new UserNotFoundException(id);
        }
        userRepository.assignEditor(id);
        return userService.getUserSummary(id);
    }

    public UserSummeryResponse dismissEditor(Long id){
        if (!userRepository.existsId(id)){
            throw new UserNotFoundException(id);
        }
        userRepository.dismissEditor(id);
        return userService.getUserSummary(id);
    }
    
}
