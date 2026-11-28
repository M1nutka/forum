package com.noname.forum.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.noname.forum.dto.post.PostRequest;
import com.noname.forum.dto.post.PostResponse;
import com.noname.forum.dto.user.UserSummeryResponse;
import com.noname.forum.entity.Post;
import com.noname.forum.entity.User;
import com.noname.forum.exception.PostNotFoundException;
import com.noname.forum.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PostService {
    private final UserService userService;
    private final PostRepository postRepository;

    public List<PostResponse> getAll(){
        return postRepository.findAllPosts().stream()
            .map(PostResponse::from)
            .toList();
    }

    public PostResponse get(Long id){
        return postRepository.findPostId(id)
            .map(PostResponse::from)
            .orElseThrow(() -> new PostNotFoundException(String.valueOf(id)));
    }

    public List<PostResponse> getUser(Long id){
        return postRepository.findUserPosts(id).stream()
            .map(PostResponse::from)
            .toList();
    }

    public PostResponse create(PostRequest request, Long authorId) {
        Post postCreate = new Post();
        postCreate.setTitle(request.title());
        postCreate.setDescription(request.description());
        postCreate.setCreatedAt(LocalDateTime.now());
        
        UserSummeryResponse authorResponse = userService.getUserSummary(authorId);

        User author = new User();
        author.setId(authorId);
        author.setUsername(authorResponse.username());

        postCreate.setAuthor(author);
        return PostResponse.from(postRepository.createPost(postCreate));
    }

    @Transactional 
    public PostResponse update(PostRequest request, Long id, Long userId){

        Optional<Post> post = postRepository.findPostId(id);
        if (post.isEmpty()) {
            throw new PostNotFoundException("Post not found where id = " + id);
        }

        if (!Objects.equals(postRepository.isAuthorPost(id),userId)) {
            throw new AccessDeniedException("User is not author post");
        }

        Post postUpdate = new Post();
        postUpdate.setTitle(request.title());
        postUpdate.setDescription(request.description());
        postUpdate.setId(id);

        postRepository.updatePost(postUpdate);

        return PostResponse.from(postRepository.findPostId(postUpdate.getId()).get());
    }

    @Transactional 
    public void delete(Long id, Long userId) {
        Optional<Post> post = postRepository.findPostId(id);
        if (post.isEmpty()) {
            throw new PostNotFoundException("Post not found where id = " + id);
        }

        if (postRepository.isAuthorPost(id) != userId) {
            throw new AccessDeniedException("User is not author post");
        }
        
        Post postDelete = new Post();
        postDelete.setId(id);
        postRepository.deletePost(postDelete);
    }
}


