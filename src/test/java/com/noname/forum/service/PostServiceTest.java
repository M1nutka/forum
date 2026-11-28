package com.noname.forum.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
import org.springframework.security.access.AccessDeniedException;

import com.noname.forum.dto.post.PostRequest;
import com.noname.forum.dto.post.PostResponse;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.Post;
import com.noname.forum.exception.PostNotFoundException;
import com.noname.forum.repository.PostRepository;
import com.noname.forum.fixture.PostFixture;
import com.noname.forum.fixture.PostRequestFixture;
import com.noname.forum.fixture.UserResponseFixture;
@ExtendWith (MockitoExtension.class)
public class PostServiceTest {
    
    @Mock 
    private PostRepository postRepository;

    @Mock 
    private UserService userService;

    @InjectMocks  
    private PostService postService;

    @Test
    void getAllPostsTest() throws Exception{
        List<Post> postsData = new ArrayList<>();
        Post post1 = PostFixture.defaultPost1();
        Post post2 = PostFixture.defaultPost2();
        postsData.add(post1);
        postsData.add(post2);

        when(postRepository.findAllPosts()).thenReturn(postsData);

        List<PostResponse> posts = postService.getAll();
        assertNotNull(posts);
        assertEquals(2, posts.size());
        assertEquals(post1.getTitle(), posts.get(0).title());
        assertEquals(post1.getDescription(), posts.get(0).description());
        assertNotNull(posts.get(0).createdAt());
        assertEquals(post1.getAuthor().getId(), posts.get(0).author().id());
        assertEquals(post1.getAuthor().getUsername(), posts.get(0).author().username());

        assertEquals(post2.getTitle(), posts.get(1).title());
        assertEquals(post2.getDescription(), posts.get(1).description());
        assertNotNull(posts.get(1).createdAt());
        assertEquals(post2.getAuthor().getId(), posts.get(1).author().id());
        assertEquals(post2.getAuthor().getUsername(), posts.get(1).author().username());

        verify(postRepository, times(1)).findAllPosts();
    }

    @Test
    void getPostTest() throws Exception{
        Long postId = 1L;
        Post postData = PostFixture.defaultPost1();

        when(postRepository.findPostId(postId)).thenReturn(Optional.of(postData));

        PostResponse post = postService.get(postId);
        assertNotNull(post);
        assertEquals(postData.getTitle(), post.title());
        assertEquals(postData.getDescription(), post.description());
        assertNotNull(post.createdAt());
        assertEquals(postData.getAuthor().getId(), post.author().id());
        assertEquals(postData.getAuthor().getUsername(), post.author().username());

        verify(postRepository, times(1)).findPostId(postId);
    }

    @Test
    void whenPostIdDoesNotExistTest() throws Exception{
        Long postId = 1L;

        when(postRepository.findPostId(postId)).thenReturn(Optional.empty());

        assertThrows(
            PostNotFoundException.class,
            () -> postService.get(postId)
        );

        verify(postRepository, times(1)).findPostId(postId);
        verifyNoMoreInteractions(postRepository);
    }

    @Test
    void createPostTest() throws Exception{
        PostRequest postDTO = PostRequestFixture.defaultPost(); 
        Post postData = PostFixture.defaultReqPost3();
        UserSummeryResponse userSummeryResponse = UserResponseFixture.defaultUser();

        when(postRepository.createPost(any(Post.class))).thenReturn(postData);
        when(userService.getUserSummary(postData.getAuthor().getId())).thenReturn(userSummeryResponse);

        PostResponse post = postService.create(postDTO, postData.getAuthor().getId());
        assertNotNull(post);
        assertEquals(postDTO.title(), post.title());
        assertEquals(postDTO.description(), post.description());
        assertNotNull(post.createdAt());
        assertEquals(postData.getAuthor().getId(), post.author().id());
        assertEquals(postData.getAuthor().getUsername(), post.author().username());

        verify(postRepository, times(1)).createPost(any(Post.class));
    }

    @Test
    void updatePostTest() throws Exception{
        PostRequest postDTO = PostRequestFixture.defaultPost(); 
        Post postData = PostFixture.defaultReqPost3();
        Long postId = 1L;

        when(postRepository.isAuthorPost(postId)).thenReturn(postData.getAuthor().getId());
        when(postRepository.findPostId(postId)).thenReturn(Optional.of(postData));

        PostResponse post = postService.update(postDTO, postId, postData.getAuthor().getId());
        assertNotNull(post);
        assertEquals(postDTO.title(), post.title());
        assertEquals(postDTO.description(), post.description());
        assertNotNull(post.createdAt());
        assertEquals(postData.getAuthor().getId(), post.author().id());
        assertEquals(postData.getAuthor().getUsername(), post.author().username());

        verify(postRepository, times(1)).isAuthorPost(postId);
        verify(postRepository, times(2)).findPostId(postId);
    }

    @Test
    void shouldThrowWhenAnotherPostUpdateTest() throws Exception{
        Long userId = 1L;
        Long postId = 1L;
        PostRequest postRequest = PostRequestFixture.defaultPost();         

        when(postRepository.findPostId(postId)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class,
            () -> postService.update(postRequest, postId, userId));

        verify(postRepository, never()).updatePost(any(Post.class));
    }

    @Test
    void updateWhereUserNotAuthorTest() throws Exception{
        Long userId = 1L;
        Long postId = 1L;
        PostRequest postDTO = PostRequestFixture.defaultPost(); 
        Post post = PostFixture.defaultPost1();

        when(postRepository.isAuthorPost(postId)).thenReturn(2L);
        when(postRepository.findPostId(postId)).thenReturn(Optional.of(post));

        assertThrows(
            AccessDeniedException.class,
            () -> postService.update(postDTO, postId, userId)
        );

        verify(postRepository, times(1)).isAuthorPost(postId);
        verifyNoMoreInteractions(postRepository);
    }

    @Test
    void deletePostTest() throws Exception{
        Long userId = 1L;
        Long postId = 1L;
        Post post = PostFixture.defaultPost1();

        when(postRepository.isAuthorPost(postId)).thenReturn(userId);
        when(postRepository.findPostId(postId)).thenReturn(Optional.of(post));

        postService.delete(postId, userId);

        verify(postRepository, times(1)).isAuthorPost(postId);
        verify(postRepository, times(1)).deletePost(any(Post.class));
    }

    @Test
    void shouldThrowWhenAnotherPostTest() throws Exception{
        Long userId = 1L;
        Long postId = 1L;        

        when(postRepository.findPostId(postId)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class,
            () -> postService.delete(postId, userId));

        verify(postRepository, never()).deletePost(any(Post.class));
    }

    @Test
    void shouldThrowWhenNotAuthorTest() throws Exception{
        Long userId = 2L;
        Long authorId = 1L;
        Long postId = 1L;        
        Post post = PostFixture.defaultPost1();

        when(postRepository.isAuthorPost(postId)).thenReturn(authorId);
        when(postRepository.findPostId(postId)).thenReturn(Optional.of(post));

        assertThrows(AccessDeniedException.class,
            () -> postService.delete(postId, userId));

        verify(postRepository, times(1)).isAuthorPost(postId);
        verify(postRepository, never()).deletePost(any(Post.class));
    }


}
