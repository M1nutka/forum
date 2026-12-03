package com.noname.forum.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.hasItems;


import java.util.Optional;

import com.noname.forum.db.AbstractPostgresIT;
import com.noname.forum.dto.user.UserCredentials;
import com.noname.forum.dto.user.UserRequestCreate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.User;
import com.noname.forum.entity.UserRole;
import com.noname.forum.fixture.UserRequestCreateFixture;
import com.noname.forum.repository.UserRepository;
import com.noname.forum.security.provider.JwtProvider;
import com.noname.forum.service.AdminService;
import com.noname.forum.service.AuthService;

@SpringBootTest 
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AdminControllerIT extends AbstractPostgresIT{
    
    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;
    @Autowired private AdminService adminService;
    @Autowired private JwtProvider jwtProvider;

    private String access;

    @BeforeEach 
    void clean(){
        userRepository.deleteAll();
    }

    @BeforeEach 
    void setUp(){
        Optional<UserCredentials> adminCredentials = userRepository.findByUsernameCredentials("admin");
        access = jwtProvider.generateAccessToken(adminCredentials.get());
    }

    @Test
    void getIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);

        mockMvc.perform(get("/admin/users/{id}", userSummeryResponse.id())
              .header("Authorization", "Bearer " + access))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
            .andExpect(jsonPath("$.email").value(userRequestCreate.email()))
            .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
            .andExpect(jsonPath("$.phone").value(userRequestCreate.phone()))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()));
    }

    @Test
    void getAccessDeniedT() throws Exception{
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        authService.register(userRequestCreate1);

        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);

        String accessNoAdmin = jwtProvider.generateAccessToken(
            userRepository.findByUsernameCredentials(userRequestCreate1.username()).get());

        mockMvc.perform(get("/admin/users/{id}", userSummeryResponse2.id())
              .header("Authorization", "Bearer " + accessNoAdmin))
            .andExpect(status().isForbidden());
    }

    @Test
    void removeIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);

        mockMvc.perform(delete("/admin/users/{id}", userSummeryResponse.id())
              .header("Authorization", "Bearer " + access))
            .andExpect(status().isOk());

        Optional<User> user = userRepository.findSummeryById(userSummeryResponse.id());
        assertTrue(user.isEmpty());
    }

    @Test
    void removeAccessDeniedIT() throws Exception{
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        authService.register(userRequestCreate1);

        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);

        String accessNoAdmin = jwtProvider.generateAccessToken(
            userRepository.findByUsernameCredentials(userRequestCreate1.username()).get());

        mockMvc.perform(delete("/admin/users/{id}", userSummeryResponse2.id())
              .header("Authorization", "Bearer " + accessNoAdmin))
            .andExpect(status().isForbidden());

        assertTrue(!userRepository.findSummeryById(userSummeryResponse2.id()).isEmpty());
    }

    @Test
    void assignAdminIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);

        mockMvc.perform(post("/admin/users/assignAdmin/{id}", userSummeryResponse.id())
              .header("Authorization", "Bearer " + access))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
            .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
            .andExpect(jsonPath("$.userRole").isArray())
            .andExpect(jsonPath("$.userRole.length()").value(2))
            .andExpect(jsonPath("$.userRole", hasItems(
                UserRole.USER.name(), 
                UserRole.ADMIN.name()
            )));
    }

    @Test
    void assignAdminAccessDeniedIT() throws Exception{
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        authService.register(userRequestCreate1);

        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);

        String accessNoAdmin = jwtProvider.generateAccessToken(
            userRepository.findByUsernameCredentials(userRequestCreate1.username()).get());

        mockMvc.perform(post("/admin/users/assignAdmin/{id}", userSummeryResponse2.id())
              .header("Authorization", "Bearer " + accessNoAdmin))
            .andExpect(status().isForbidden());

        Optional<User> user =  userRepository.findSummeryById(userSummeryResponse2.id());

        assertTrue(!user.isEmpty());
        assertTrue(!user.get().getUserRole().contains(UserRole.ADMIN));
    }

    @Test
    void assignEditorIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);

        mockMvc.perform(post("/admin/users/assignEditor/{id}", userSummeryResponse.id())
              .header("Authorization", "Bearer " + access))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
            .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
            .andExpect(jsonPath("$.userRole").isArray())
            .andExpect(jsonPath("$.userRole.length()").value(2))
            .andExpect(jsonPath("$.userRole", hasItems(
                UserRole.USER.name(), 
                UserRole.EDITOR.name()
            )));
    }

    @Test
    void assignEditorAccessDeniedIT() throws Exception{
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        authService.register(userRequestCreate1);

        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);

        String accessNoAdmin = jwtProvider.generateAccessToken(
            userRepository.findByUsernameCredentials(userRequestCreate1.username()).get());

        mockMvc.perform(post("/admin/users/assignEditor/{id}", userSummeryResponse2.id())
              .header("Authorization", "Bearer " + accessNoAdmin))
            .andExpect(status().isForbidden());

        Optional<User> user =  userRepository.findSummeryById(userSummeryResponse2.id());

        assertTrue(!user.isEmpty());
        assertTrue(!user.get().getUserRole().contains(UserRole.EDITOR));
    }

    @Test
    void dismissEditorIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        UserSummeryResponse userSummeryResponse = authService.register(userRequestCreate);
        adminService.assignEditor(userSummeryResponse.id());

        mockMvc.perform(post("/admin/users/dismissEditor/{id}", userSummeryResponse.id())
              .header("Authorization", "Bearer " + access))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
            .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()));
    }

    @Test
    void dismissEditorAccessDeniedIT() throws Exception{
        UserRequestCreate userRequestCreate1 = UserRequestCreateFixture.defaultRequestCreate1();
        authService.register(userRequestCreate1);

        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);
        adminService.assignEditor(userSummeryResponse2.id());

        String accessNoAdmin = jwtProvider.generateAccessToken(
            userRepository.findByUsernameCredentials(userRequestCreate1.username()).get());

        mockMvc.perform(post("/admin/users/dismissEditor/{id}", userSummeryResponse2.id())
              .header("Authorization", "Bearer " + accessNoAdmin))
            .andExpect(status().isForbidden());

        Optional<User> user =  userRepository.findSummeryById(userSummeryResponse2.id());

        assertTrue(!user.isEmpty());
        assertTrue(user.get().getUserRole().contains(UserRole.EDITOR));
    }
}
