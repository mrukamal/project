package com.projects.social.controller;

import com.projects.social.exceptions.GlobalExceptionHandler;
import tools.jackson.databind.ObjectMapper;
import com.projects.social.dto.PostDTO;
import com.projects.social.dto.SearchDTO;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.MemberRepository;
import com.projects.social.service.PostService;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PostControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PostService postService;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private PostController postController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(postController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAllPosts_ShouldReturnList() throws Exception {
        Member member = Member.builder().id(1L).build();
        Post post = Post.builder().id(1L).message("Post 1").member(member).comments(new ArrayList<>()).build();
        when(postService.findAll()).thenReturn(Arrays.asList(post));

        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Post 1"));
    }

    @Test
    void getPostById_ShouldReturnPost_WhenExists() throws Exception {
        Member member = Member.builder().id(1L).build();
        Post post = Post.builder().id(1L).message("Post 1").member(member).comments(new ArrayList<>()).build();
        when(postService.findById(1L)).thenReturn(Optional.of(post));

        mockMvc.perform(get("/api/v1/posts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Post 1"));
    }

    @Test
    void getPostById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        when(postService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/posts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getPostsBySearchKey_ShouldReturnFilteredList() throws Exception {
        Member member = Member.builder().id(1L).build();
        Post post1 = Post.builder().id(1L).message("Hello world").member(member).comments(new ArrayList<>()).build();
        Post post2 = Post.builder().id(2L).message("Goodbye").member(member).comments(new ArrayList<>()).build();
        when(postService.findAll()).thenReturn(Arrays.asList(post1, post2));

        SearchDTO searchDTO = SearchDTO.builder().searchKey("Hello").build();

        mockMvc.perform(post("/api/v1/posts/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].message").value("Hello world"));
    }

    @Test
    void createPost_ShouldReturnCreated() throws Exception {
        PostDTO postDTO = PostDTO.builder().message("New Post").memberId(1L).build();
        Member member = Member.builder().id(1L).build();
        Post savedPost = Post.builder().id(1L).message("New Post").member(member).comments(new ArrayList<>()).build();
        
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(postService.save(any(Post.class))).thenReturn(savedPost);

        mockMvc.perform(post("/api/v1/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(postDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.message").value("New Post"));
    }

    @Test
    void createPost_ShouldReturnBadRequest_WhenInvalid() throws Exception {
        PostDTO postDTO = PostDTO.builder().message("").memberId(null).build();

        mockMvc.perform(post("/api/v1/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(postDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updatePost_ShouldReturnUpdated() throws Exception {
        PostDTO postDTO = PostDTO.builder().message("Updated Message").memberId(1L).build();
        Post existingPost = Post.builder().id(1L).message("Old Message").member(Member.builder().id(1L).build()).comments(new ArrayList<>()).build();
        Post updatedPost = Post.builder().id(1L).message("Updated Message").member(Member.builder().id(1L).build()).comments(new ArrayList<>()).build();

        when(postService.findById(1L)).thenReturn(Optional.of(existingPost));
        when(postService.save(any(Post.class))).thenReturn(updatedPost);

        mockMvc.perform(put("/api/v1/posts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(postDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated Message"));
    }

    @Test
    void getPostsByMemberId_ShouldReturnList() throws Exception {
        Long memberId = 1L;
        Post post = Post.builder()
                .id(1L)
                .message("Post 1")
                .member(Member.builder().id(memberId).build())
                .createdDate(java.time.LocalDateTime.now())
                .comments(new ArrayList<>())
                .build();
        when(postService.findPostsByMemberId(memberId)).thenReturn(Arrays.asList(post));

        mockMvc.perform(get("/api/v1/posts/member/1")
                        .param("take", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Post 1"));
    }

    @Test
    void getPostsByMemberId_ShouldReturnListWithDefaultTake() throws Exception {
        Long memberId = 1L;
        Post post = Post.builder()
                .id(1L)
                .message("Post 1")
                .member(Member.builder().id(memberId).build())
                .createdDate(java.time.LocalDateTime.now())
                .comments(new ArrayList<>())
                .build();
        when(postService.findPostsByMemberId(memberId)).thenReturn(Arrays.asList(post));

        mockMvc.perform(get("/api/v1/posts/member/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Post 1"));
    }

    @Test
    void deletePost_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/posts/1"))
                .andExpect(status().isNoContent());
    }
}
