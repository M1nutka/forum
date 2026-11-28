package com.noname.forum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.noname.forum.dto.user.UserRequestUpdate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.User;
import com.noname.forum.exception.UserNotFoundException;
import com.noname.forum.repository.UserRepository;
import com.noname.forum.fixture.UserFixture;
import com.noname.forum.fixture.UserRequestUpdateFixture;
import com.noname.forum.fixture.UserRoleFixture;

@ExtendWith (MockitoExtension.class)
public class UserServiceTest {
    @Mock 
    private UserRepository userRepository;

    @InjectMocks  
    private UserService userService;

    @Test 
    void getAllUserTest() throws Exception {
        User user1 = UserFixture.defaultUser1();
        User user2 = UserFixture.defaultUser2();
        List<User> usersData = new ArrayList<>();
        usersData.add(user1);
        usersData.add(user2);

        when(userRepository.findAll()).thenReturn(usersData);

        List<UserSummeryResponse> users = userService.getAll();
        assertNotNull(users);
        assertEquals(2, users.size());
        assertEquals(user1.getId(), users.get(0).id());
        assertEquals(user1.getUsername(), users.get(0).username());
        assertEquals(user1.getName(), users.get(0).name());
        assertEquals(user1.getLastname(), users.get(0).lastname());
        assertEquals(user1.getBornIs(), users.get(0).bornIs());
        assertTrue(users.get(0).isActive());
        assertEquals(user1.getDescription(), users.get(0).description());
        assertEquals(UserRoleFixture.usersRoles(), users.get(0).userRole());
       
        assertEquals(user2.getId(), users.get(1).id());
        assertEquals(user2.getUsername(), users.get(1).username());
        assertEquals(user2.getName(), users.get(1).name());
        assertEquals(user2.getLastname(), users.get(1).lastname());
        assertEquals(user2.getBornIs(), users.get(1).bornIs());
        assertTrue(users.get(1).isActive());
        assertEquals(user2.getDescription(), users.get(1).description());
        assertEquals(UserRoleFixture.usersRoles(), users.get(1).userRole());

        verify(userRepository, times(1)).findAll();
    }

    @Test 
    void getUserTest() throws Exception {
        User userData = UserFixture.defaultUser1();
            
        when(userRepository.findSummeryById(userData.getId())).thenReturn(Optional.of(userData));

        UserSummeryResponse user = userService.getUserSummary(userData.getId());
        assertNotNull(user);
        assertEquals(user.id(), user.id());
        assertEquals(user.username(), user.username());
        assertEquals(user.name(), user.name());
        assertEquals(user.lastname(), user.lastname());
        assertEquals(user.bornIs(), user.bornIs());
        assertTrue(user.isActive());
        assertEquals(user.description(), user.description());
        assertEquals(UserRoleFixture.usersRoles(), user.userRole());

        verify(userRepository, times(1)).findSummeryById(userData.getId());
    }

    @Test 
    void whenUserIdDoesNotExistTest() throws Exception {
        User user = UserFixture.defaultUser1();
            
        when(userRepository.findSummeryById(user.getId())).thenReturn(Optional.empty());
        assertThrows(
            UserNotFoundException.class,
            () -> userService.getUserSummary(user.getId())
        );

        verify(userRepository, times(1)).findSummeryById(user.getId());
        verifyNoMoreInteractions(userRepository);
    }


    @Test 
    void updateUserTest() throws Exception {
        User userData = UserFixture.defaultUser1();
        UserRequestUpdate updateDTO = UserRequestUpdateFixture.defaultRequestUpdate();

        when(userRepository.findSummeryById(userData.getId())).thenReturn(Optional.of(userData));
    
        UserSummeryResponse user = userService.update(userData.getId(), updateDTO);
        assertNotNull(user);
        assertEquals(user.id(), user.id());
        assertEquals(user.username(), user.username());
        assertEquals(user.name(), user.name());
        assertEquals(user.lastname(), user.lastname());
        assertEquals(user.bornIs(), user.bornIs());
        assertTrue(user.isActive());
        assertEquals(user.description(), user.description());
        assertEquals(UserRoleFixture.usersRoles(), user.userRole());

        verify(userRepository, times(1)).update(any(User.class));
    }

    @Test 
    void shouldThrowWhenAnotherUserUpdateTest() throws Exception {
        User user = UserFixture.defaultUser1();
        UserRequestUpdate updateDTO = UserRequestUpdateFixture.defaultRequestUpdate();

        when(userRepository.findSummeryById(user.getId())).thenReturn(Optional.empty());
    
        assertThrows(
            UserNotFoundException.class,
            () -> userService.update(user.getId(), updateDTO)
        );
    }

    @Test 
    void deleteUserTest() throws Exception {
        Long userId = 1L;            
        
        userService.delete(userId);

        verify(userRepository, times(1)).delete(userId);
    }

}
