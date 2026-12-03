package com.noname.forum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.noname.forum.db.AbstractPostgresIT;
import com.noname.forum.dto.user.UserRequestCreate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.exception.UserNotFoundException;
import com.noname.forum.fixture.UserRequestCreateFixture;
import com.noname.forum.fixture.UserRoleFixture;
import com.noname.forum.repository.UserRepository;

@SpringBootTest 
@ActiveProfiles("test")
public class AdminServiceIT extends AbstractPostgresIT{

    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;
    @Autowired private AdminService adminService;
    
    @BeforeEach 
    void clean(){
        userRepository.deleteAll();
    }

    @Test
    void assignAdmin() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        
        UserSummeryResponse userResponse = adminService.assignAdmin(userSummeryResponse.id());
        assertNotNull(userResponse);
        assertNotNull(userResponse.id());
        assertEquals(userRequestCreate.username(), userResponse.username());
        assertEquals(userRequestCreate.name(), userResponse.name());
        assertEquals(userRequestCreate.lastname(), userResponse.lastname());
        assertEquals(userRequestCreate.bornIs(), userResponse.bornIs());
        assertTrue(userResponse.isActive());
        assertEquals(userRequestCreate.description(), userResponse.description());
        assertEquals(UserRoleFixture.adminUserRoles(), userResponse.userRole());
    }

    @Test
    void assignAdminNoExist() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> adminService.assignAdmin(userSummeryResponse.id() + 1)
        );

        assert(exception.getMessage()).contains(String.valueOf(userSummeryResponse.id() + 1));
    }

    @Test
    void assignEditor() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        
        UserSummeryResponse userResponse = adminService.assignEditor(userSummeryResponse.id());
        assertNotNull(userResponse);
        assertNotNull(userResponse.id());
        assertEquals(userRequestCreate.username(), userResponse.username());
        assertEquals(userRequestCreate.name(), userResponse.name());
        assertEquals(userRequestCreate.lastname(), userResponse.lastname());
        assertEquals(userRequestCreate.bornIs(), userResponse.bornIs());
        assertTrue(userResponse.isActive());
        assertEquals(userRequestCreate.description(), userResponse.description());
        assertEquals(UserRoleFixture.userEditorRoles(), userResponse.userRole());
    }

    @Test
    void assignEditorNoExist() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> adminService.assignEditor(userSummeryResponse.id() + 1)
        );

        assert(exception.getMessage()).contains(String.valueOf(userSummeryResponse.id() + 1));
    }

    @Test
    void dismissEditor() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        adminService.assignEditor(userSummeryResponse.id());
        
        UserSummeryResponse userResponse = adminService.dismissEditor(userSummeryResponse.id());
        assertNotNull(userResponse);
        assertNotNull(userResponse.id());
        assertEquals(userRequestCreate.username(), userResponse.username());
        assertEquals(userRequestCreate.name(), userResponse.name());
        assertEquals(userRequestCreate.lastname(), userResponse.lastname());
        assertEquals(userRequestCreate.bornIs(), userResponse.bornIs());
        assertTrue(userResponse.isActive());
        assertEquals(userRequestCreate.description(), userResponse.description());
        assertEquals(UserRoleFixture.usersRoles(), userResponse.userRole());
    }

    @Test
    void dismissEditorNoExist() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        adminService.assignEditor(userSummeryResponse.id());
        
        UserNotFoundException exception = assertThrows(
            UserNotFoundException.class, 
            () -> adminService.dismissEditor(userSummeryResponse.id() + 1)
        );

        assert(exception.getMessage()).contains(String.valueOf(userSummeryResponse.id() + 1));
    }
}
