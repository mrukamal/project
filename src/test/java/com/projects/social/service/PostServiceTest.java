package com.projects.social.service;

import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostService postService;

    @Test
    void findAll_ShouldReturnListOfPosts() {
        Post post1 = Post.builder().id(1L).message("Post 1").build();
        Post post2 = Post.builder().id(2L).message("Post 2").build();
        when(postRepository.findAll()).thenReturn(Arrays.asList(post1, post2));

        List<Post> result = postService.findAll();

        assertEquals(2, result.size());
        verify(postRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnPost_WhenFound() {
        Post post = Post.builder().id(1L).message("Post 1").build();
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));

        Optional<Post> result = postService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Post 1", result.get().getMessage());
        verify(postRepository, times(1)).findById(1L);
    }

    @Test
    void save_ShouldReturnSavedPost() {
        Post post = Post.builder().message("New Post").build();
        Post savedPost = Post.builder().id(1L).message("New Post").build();
        when(postRepository.save(post)).thenReturn(savedPost);

        Post result = postService.save(post);

        assertNotNull(result.getId());
        assertEquals("New Post", result.getMessage());
        verify(postRepository, times(1)).save(post);
    }

    @Test
    void deleteById_ShouldCallRepositoryDelete() {
        Long postId = 1L;
        doNothing().when(postRepository).deleteById(postId);

        postService.deleteById(postId);

        verify(postRepository, times(1)).deleteById(postId);
    }

    @Test
    void findPostsByMemberId_ShouldReturnListOfPosts() {
        Long memberId = 1L;
        Post post1 = Post.builder().id(1L).message("Post 1").build();
        when(postRepository.findById(memberId)).thenReturn(Optional.of(Post.builder().id(memberId).build()));
        when(postRepository.findPostByMember(any(Member.class))).thenReturn(Arrays.asList(post1));

        List<Post> result = postService.findPostsByMemberId(memberId);

        assertEquals(1, result.size());
        verify(postRepository, times(1)).findPostByMember(any(Member.class));
    }
}
