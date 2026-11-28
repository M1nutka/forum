package com.noname.forum.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.noname.forum.dto.user.UserDetailsResponse;
import com.noname.forum.dto.user.UserRequestUpdate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.User;
import com.noname.forum.exception.UserNotFoundException;
import com.noname.forum.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class UserService {

    private final UserRepository userRepository;

    public List<UserSummeryResponse> getAll(){
        
        return userRepository.findAll().stream()
            .map(UserSummeryResponse::from)
            .toList();
    }

    public UserSummeryResponse getUserSummary(Long id){
        return userRepository.findSummeryById(id)
            .map(UserSummeryResponse::from)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    public UserDetailsResponse getUserDetails(Long id){
        return userRepository.findDetailsById(id)
            .map(UserDetailsResponse::from)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional 
    public UserSummeryResponse update(Long id, UserRequestUpdate updateRequest){
        Optional<User> userFound = userRepository.findSummeryById(id);
        if (userFound.isEmpty()){
            throw new  UserNotFoundException(id);
        }
        User user = new User();
        user.setId(id);
        user.setUsername(userFound.get().getUsername());
        user.setEmail(updateRequest.email());
        user.setName(updateRequest.name());
        user.setLastname(updateRequest.lastname());
        user.setBornIs(updateRequest.bornIs());
        user.setIsActive(userFound.get().getIsActive());
        user.setPhone(updateRequest.phone());
        user.setDescription(updateRequest.description());
        user.setUserRole(userFound.get().getUserRole());

        userRepository.update(user);
        return UserSummeryResponse.from(user);
    }

    public void delete(Long userId){
        userRepository.delete(userId);
    } 

    public Optional<User> getByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
