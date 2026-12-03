package com.noname.forum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.noname.forum.db.AbstractPostgresIT;
import com.noname.forum.dto.user.UserRequestCreate;
import com.noname.forum.dto.user.UserRequestUpdate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.User;
import com.noname.forum.exception.UserNotFoundException;
import com.noname.forum.fixture.UserRequestCreateFixture;
import com.noname.forum.fixture.UserRequestUpdateFixture;
import com.noname.forum.fixture.UserRoleFixture;
import com.noname.forum.repository.UserRepository;



@SpringBootTest 
@ActiveProfiles("test")
public class UserServiceIT extends AbstractPostgresIT{
    
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private AuthService authService;

    @BeforeEach 
    void clean(){
        userRepository.deleteAll();
    }

    @Test 
    void getAllUserIT() throws Exception {
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userResponse1 = authService.register(userRequestCreate1);
        UserSummeryResponse userResponse2 = authService.register(userRequestCreate2);

        List<UserSummeryResponse> users = userService.getAll();
        assertNotNull(users);
        assertEquals(3, users.size());
        assertEquals(userResponse1.id(), users.get(1).id());
        assertEquals(userRequestCreate1.username(), users.get(1).username());
        assertEquals(userRequestCreate1.name(), users.get(1).name());
        assertEquals(userRequestCreate1.lastname(), users.get(1).lastname());
        assertEquals(userRequestCreate1.bornIs(), users.get(1).bornIs());
        assertTrue(users.get(1).isActive());
        assertEquals(userRequestCreate1.description(), users.get(1).description());
        assertEquals(UserRoleFixture.usersRoles(), users.get(1).userRole());
       
        assertEquals(userResponse2.id(), users.get(2).id());
        assertEquals(userRequestCreate2.username(), users.get(2).username());
        assertEquals(userRequestCreate2.name(), users.get(2).name());
        assertEquals(userRequestCreate2.lastname(), users.get(2).lastname());
        assertEquals(userRequestCreate2.bornIs(), users.get(2).bornIs());
        assertTrue(users.get(2).isActive());
        assertEquals(userRequestCreate2.description(), users.get(2).description());
        assertEquals(UserRoleFixture.usersRoles(), users.get(2).userRole());
    }

    @Test 
    void getUserIT() throws Exception {
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userResponse = authService.register(userRequestCreate);

        UserSummeryResponse user = userService.getUserSummary(userResponse.id());
        assertNotNull(user);
        assertEquals(userResponse.id(), user.id());
        assertEquals(userRequestCreate.username(), user.username());
        assertEquals(userRequestCreate.name(), user.name());
        assertEquals(userRequestCreate.lastname(), user.lastname());
        assertEquals(userRequestCreate.bornIs(), user.bornIs());
        assertTrue(user.isActive());
        assertEquals(userRequestCreate.description(), user.description());
        assertEquals(UserRoleFixture.usersRoles(), user.userRole());
    }

    @Test 
    void getUserNotFoundIT() throws Exception {
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> userService.getUserSummary(0L)
        );

        assert(exception.getMessage()).contains(String.valueOf(0L));
    }

    @Test 
    void updateUserIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userResponse = authService.register(userRequestCreate);

        UserRequestUpdate userRequestUpdate = UserRequestUpdateFixture.defaultRequestUpdate();
        UserSummeryResponse user = userService.update(userResponse.id(), userRequestUpdate);
        assertNotNull(user);
        assertEquals(userResponse.id(), user.id());
        assertEquals(userRequestCreate.username(), user.username());
        assertEquals(userRequestUpdate.name(), user.name());
        assertEquals(userRequestUpdate.lastname(), user.lastname());
        assertEquals(userRequestUpdate.bornIs(), user.bornIs());
        assertTrue(user.isActive());
        assertEquals(userRequestUpdate.description(), user.description());
        assertEquals(UserRoleFixture.usersRoles(), user.userRole());

        UserSummeryResponse userUpdated = userService.getUserSummary(userResponse.id());

        assertNotNull(userUpdated);
        assertEquals(userResponse.id(), userUpdated.id());
        assertEquals(userResponse.id(), userUpdated.id());
        assertEquals(userRequestCreate.username(), userUpdated.username());
        assertEquals(userRequestUpdate.name(), userUpdated.name());
        assertEquals(userRequestUpdate.lastname(), userUpdated.lastname());
        assertEquals(userRequestUpdate.bornIs(), userUpdated.bornIs());
        assertTrue(userUpdated.isActive());
        assertEquals(userRequestUpdate.description(), userUpdated.description());
        assertEquals(UserRoleFixture.usersRoles(), userUpdated.userRole());
    }

    @Test 
    void updateUserNotFoundIT() throws Exception{        
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> userService.update(0L, UserRequestUpdateFixture.defaultRequestUpdate())
        );

        assert(exception.getMessage()).contains(String.valueOf(0L));
    }

    @Test 
    void deleteUserIT() throws Exception{
        UserSummeryResponse userResponse = authService.register(UserRequestCreateFixture.defaultRequestCreate1());
        
        userService.delete(userResponse.id());

        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> userService.getUserSummary(userResponse.id())
        );

        assert(exception.getMessage()).contains(String.valueOf(userResponse.id()));
    }

    @Test 
    void getByUsernameIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userResponse = authService.register(userRequestCreate);

        User user = userService.getByUsername(userResponse.username()).get();
        assertNotNull(user);
        assertEquals(userResponse.id(), user.getId());
        assertEquals(userRequestCreate.username(), user.getUsername());
        assertEquals(userRequestCreate.name(), user.getName());
        assertEquals(userRequestCreate.lastname(), user.getLastname());
        assertEquals(userRequestCreate.bornIs(), user.getBornIs());
        assertTrue(user.getIsActive());
        assertEquals(userRequestCreate.description(), user.getDescription());
        assertEquals(UserRoleFixture.usersRoles(), user.getUserRole());
    }

    @Test 
    void UserNotFoundByUsernameIT() throws Exception{
        Optional<User> user = userService.getByUsername("testdata");
        assertTrue(user.isEmpty());
    }

}
