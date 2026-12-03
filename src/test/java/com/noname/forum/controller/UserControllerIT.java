package com.noname.forum.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jayway.jsonpath.JsonPath;
import com.noname.forum.db.AbstractPostgresIT;
import com.noname.forum.dto.jwt.JwtRequest;
import com.noname.forum.dto.user.UserCredentials;
import com.noname.forum.dto.user.UserRequestCreate;
import com.noname.forum.dto.user.UserRequestUpdate;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.UserRole;
import com.noname.forum.repository.UserRepository;
import com.noname.forum.security.provider.JwtProvider;
import com.noname.forum.service.AuthService;
import com.noname.forum.fixture.JwtRequestFixture;
import com.noname.forum.fixture.UserRequestCreateFixture;
import com.noname.forum.fixture.UserRequestUpdateFixture;

@SpringBootTest 
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserControllerIT extends AbstractPostgresIT{

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private AuthService authService;
    @Autowired private JwtProvider jwtProvider;

    private ObjectMapper objectMapper;

    private String accessToken;
    private UserSummeryResponse userResponse;
    private UserRequestCreate userRequestCreate;

    @BeforeEach 
    void clean(){
        userRepository.deleteAll();
    }

    @BeforeEach 
    void setUp(){
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        userRequestCreate = UserRequestCreateFixture.defaultRequestCreate1();
        userResponse = authService.register(userRequestCreate);

        UserCredentials userCredentials = new UserCredentials(
            userResponse.id(), userResponse.username(), userRequestCreate.password());
        accessToken = jwtProvider.generateAccessToken(userCredentials);
    }

    @Test 
    void getAllIT() throws Exception{
        UserRequestCreate userRequestCreate2 = UserRequestCreateFixture.defaultRequestCreate2();
        UserSummeryResponse userSummeryResponse2 = authService.register(userRequestCreate2);

        mockMvc.perform(get("/users")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[1].id").value(userResponse.id()))
            .andExpect(jsonPath("$[1].username").value(userResponse.username()))
            .andExpect(jsonPath("$[1].name").value(userResponse.name()))
            .andExpect(jsonPath("$[1].lastname").value(userResponse.lastname()))
            .andExpect(jsonPath("$[1].bornIs").value(String.valueOf(userResponse.bornIs())))
            .andExpect(jsonPath("$[1].isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$[1].description").value(userResponse.description()))
            .andExpect(jsonPath("$[1].userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$[2].id").value(userSummeryResponse2.id()))
            .andExpect(jsonPath("$[2].username").value(userSummeryResponse2.username()))
            .andExpect(jsonPath("$[2].name").value(userSummeryResponse2.name()))
            .andExpect(jsonPath("$[2].lastname").value(userSummeryResponse2.lastname()))
            .andExpect(jsonPath("$[2].bornIs").value(String.valueOf(userSummeryResponse2.bornIs())))
            .andExpect(jsonPath("$[2].isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$[2].description").value(userSummeryResponse2.description()))
            .andExpect(jsonPath("$[2].userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$").isArray());
    }

    @Test 
    void getIT() throws Exception{
        mockMvc.perform(get("/users/{id}", userResponse.id())
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(userResponse.id()))
            .andExpect(jsonPath("$.username").value(userResponse.username()))
            .andExpect(jsonPath("$.name").value(userResponse.name()))
            .andExpect(jsonPath("$.lastname").value(userResponse.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userResponse.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userResponse.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()))
            .andReturn();
    }

    @Test 
    void whenUserIdDoesNotExistIT() throws Exception {
        Long userId = 0L;
        
        mockMvc.perform(get("/users/{id}", userId)
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isNotFound());
    }

    @Test 
    void incorrectDataCreateIT() throws Exception{
        UserRequestCreate incorrectRequest = UserRequestCreateFixture.incorrectRequestCreate();

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incorrectRequest)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test 
    void getProfileIT() throws Exception{
        mockMvc.perform(get("/users/profile")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(userResponse.id()))
            .andExpect(jsonPath("$.username").value(userResponse.username()))
            .andExpect(jsonPath("$.email").value(userRequestCreate.email()))
            .andExpect(jsonPath("$.name").value(userResponse.name()))
            .andExpect(jsonPath("$.lastname").value(userResponse.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userResponse.bornIs())))
            .andExpect(jsonPath("$.phone").value(userRequestCreate.phone()))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userResponse.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()))
            .andReturn();
    }

    @Test 
    void shouldCreateAndRetriveIT() throws Exception{
        UserRequestCreate userRequestCreate = UserRequestCreateFixture.defaultRequestCreate2();

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequestCreate)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
            .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();

        JwtRequest jwtRequest = JwtRequestFixture.defultJwtRequest2();

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(jwtRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isString())
            .andExpect(jsonPath("$.refreshToken").isString())
            .andReturn();

        Integer userId = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        String accessToken = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");
    
        mockMvc.perform(get("/users/{id}", userId)
            .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value(userRequestCreate.username()))
                .andExpect(jsonPath("$.name").value(userRequestCreate.name()))
                .andExpect(jsonPath("$.lastname").value(userRequestCreate.lastname()))
                .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestCreate.bornIs())))
                .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
                .andExpect(jsonPath("$.description").value(userRequestCreate.description()))
                .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn();
    }

    @Test 
    void updateIT() throws Exception{
        UserRequestUpdate userRequestUpdate = UserRequestUpdateFixture.defaultRequestUpdate();

        mockMvc.perform(put("/users")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userRequestUpdate)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.username").value(userResponse.username()))
            .andExpect(jsonPath("$.name").value(userRequestUpdate.name()))
            .andExpect(jsonPath("$.lastname").value(userRequestUpdate.lastname()))
            .andExpect(jsonPath("$.bornIs").value(String.valueOf(userRequestUpdate.bornIs())))
            .andExpect(jsonPath("$.isActive").value(String.valueOf(true)))
            .andExpect(jsonPath("$.description").value(userRequestUpdate.description()))
            .andExpect(jsonPath("$.userRole").value(UserRole.USER.name()))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn();
    }

    @Test 
    void incorrectDataUpdateIT() throws Exception{
        UserRequestUpdate incorrectRequest = UserRequestUpdateFixture.incorrectRequest();

        mockMvc.perform(put("/users")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incorrectRequest)))
            .andExpect(status().isBadRequest())
            .andReturn();
    }

    @Test 
    void deleteIT() throws Exception{
        mockMvc.perform(delete("/users")
                .header("Authorization", "Bearer " + accessToken))
            .andExpect(status().isOk())
            .andReturn();
    }

}
