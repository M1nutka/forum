package com.noname.forum.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.noname.forum.dto.post.PostResponse;
import com.noname.forum.fixture.PostResponseFixture;
import com.noname.forum.service.PostService;;

@ExtendWith (MockitoExtension.class)
public class PostControllerTest {
    
    @Mock 
    private PostService postService;

    @InjectMocks  
    private PostController postController;

    private MockMvc mockMvc;

    @BeforeEach 
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(postController).build();
    }

    @Test 
    void getAllPostsTest() throws Exception{
        PostResponse postResponse1 = PostResponseFixture.defaultPostResponse1();
        PostResponse postResponse2 = PostResponseFixture.defaultPostResponse2();
        List<PostResponse> posts = new ArrayList<>();
        posts.add(postResponse1);
        posts.add(postResponse2);

        when(postService.getAll()).thenReturn(posts);
        
        mockMvc.perform(get("/posts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value(postResponse1.title()))
            .andExpect(jsonPath("$[0].description").value(postResponse1.description()))
            .andExpect(jsonPath("$[0].createdAt").isString())
            .andExpect(jsonPath("$[0].author.id").value(postResponse1.author().id()))
            .andExpect(jsonPath("$[0].author.username").value(postResponse1.author().username()))
            .andExpect(jsonPath("$[1].title").value(postResponse2.title()))
            .andExpect(jsonPath("$[1].description").value(postResponse2.description()))
            .andExpect(jsonPath("$[1].createdAt").isString())
            .andExpect(jsonPath("$[1].author.id").value(postResponse2.author().id()))
            .andExpect(jsonPath("$[1].author.username").value(postResponse2.author().username()))
            .andExpect(jsonPath("$").isArray());

        verify(postService, times(1)).getAll();
    }

    @Test
    void getPostTest() throws Exception{
        PostResponse post = PostResponseFixture.defaultPostResponse1();
        Long postId = 1L;

        when(postService.get(postId)).thenReturn(post);

        mockMvc.perform(get("/posts/{id}", postId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value(post.title()))
            .andExpect(jsonPath("$.description").value(post.description()))
            .andExpect(jsonPath("$.createdAt").isString())
            .andExpect(jsonPath("$.author.id").value(post.author().id()))
            .andExpect(jsonPath("$.author.username").value(post.author().username()));

        verify(postService, times(1)).get(postId);
    }

    @Test 
    void getAllPostsUserTest() throws Exception{
        PostResponse postResponse2 = PostResponseFixture.defaultPostResponse2();
        PostResponse postResponse3 = PostResponseFixture.defaultPostResponse3();
        List<PostResponse> posts = new ArrayList<>();
        posts.add(postResponse2);
        posts.add(postResponse3);
        Long id = 2L;

        when(postService.getUser(id)).thenReturn(posts);
        
        mockMvc.perform(get("/posts/user/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].title").value(postResponse2.title()))
            .andExpect(jsonPath("$[0].description").value(postResponse2.description()))
            .andExpect(jsonPath("$[0].createdAt").isString())
            .andExpect(jsonPath("$[0].author.id").value(postResponse2.author().id()))
            .andExpect(jsonPath("$[0].author.username").value(postResponse2.author().username()))
            .andExpect(jsonPath("$[1].title").value(postResponse3.title()))
            .andExpect(jsonPath("$[1].description").value(postResponse3.description()))
            .andExpect(jsonPath("$[1].createdAt").isString())
            .andExpect(jsonPath("$[1].author.id").value(postResponse3.author().id()))
            .andExpect(jsonPath("$[1].author.username").value(postResponse3.author().username()))
            .andExpect(jsonPath("$").isArray());

        verify(postService, times(1)).getUser(id);
    }

}
