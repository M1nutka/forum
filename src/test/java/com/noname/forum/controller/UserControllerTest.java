package com.noname.forum.controller;


import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.UserRole;
import com.noname.forum.fixture.UserResponseFixture;
import com.noname.forum.service.UserService;

@ExtendWith (MockitoExtension.class)
public class UserControllerTest {
    
    @Mock 
    private UserService userService;

    @InjectMocks 
    private UserController userController;

    @Autowired 
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;


    @BeforeEach 
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Test 
    void getAllUserTest() throws Exception {
        UserSummeryResponse userSummeryResponse1 = UserResponseFixture.defaultUser();
        UserSummeryResponse userSummeryResponse2 = UserResponseFixture.defaultUser2();  
        List<UserSummeryResponse> users = new ArrayList<>();
        users.add(userSummeryResponse1);
        users.add(userSummeryResponse2);

        when(userService.getAll()).thenReturn(users);
        mockMvc.perform(get("/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].username").value(userSummeryResponse1.username()))
            .andExpect(jsonPath("$[0].name").value(userSummeryResponse1.name()))
            .andExpect(jsonPath("$[0].lastname").value(userSummeryResponse1.lastname()))
            .andExpect(jsonPath("$[0].bornIs").value(String.valueOf(userSummeryResponse1.bornIs())))
            .andExpect(jsonPath("$[0].isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$[0].description").value(userSummeryResponse1.description()))
            .andExpect(jsonPath("$[0].userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$[1].username").value(userSummeryResponse2.username()))
            .andExpect(jsonPath("$[1].name").value(userSummeryResponse2.name()))
            .andExpect(jsonPath("$[1].lastname").value(userSummeryResponse2.lastname()))
            .andExpect(jsonPath("$[1].bornIs").value(String.valueOf(userSummeryResponse2.bornIs())))
            .andExpect(jsonPath("$[1].isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$[1].description").value(userSummeryResponse2.description()))
            .andExpect(jsonPath("$[1].userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$").isArray());
        verify(userService, times(1)).getAll();
    }

    @Test 
    void getUserTest() throws Exception {
        UserSummeryResponse user = UserResponseFixture.defaultUser();
        Long userId = 1L;

        when(userService.getUserSummary(userId)).thenReturn(user);
        
        mockMvc.perform(get("/users/{id}", userId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value(user.username()))
            .andExpect(jsonPath("$.name").value(user.name()))
            .andExpect(jsonPath("$.lastname").value(user.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(user.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(user.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()));

        verify(userService, times(1)).getUserSummary(userId);
    }

}
