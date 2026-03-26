package com.lexisnexis.social.controller;

import tools.jackson.databind.ObjectMapper;
import com.lexisnexis.social.dto.CommentDTO;
import com.lexisnexis.social.model.Comment;
import com.lexisnexis.social.model.Member;
import com.lexisnexis.social.model.Post;
import com.lexisnexis.social.repository.MemberRepository;
import com.lexisnexis.social.repository.PostRepository;
import com.lexisnexis.social.service.CommentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CommentService commentService;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private CommentController commentController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(commentController).build();
    }

    @Test
    void getAllComments_ShouldReturnList() throws Exception {
        Comment comment = Comment.builder().id(1L).message("Comment 1").build();
        when(commentService.findAll()).thenReturn(Arrays.asList(comment));

        mockMvc.perform(get("/api/v1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Comment 1"));
    }

    @Test
    void getCommentById_ShouldReturnComment_WhenExists() throws Exception {
        Comment comment = Comment.builder().id(1L).message("Comment 1").build();
        when(commentService.findById(1L)).thenReturn(Optional.of(comment));

        mockMvc.perform(get("/api/v1/comments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Comment 1"));
    }

    @Test
    void createComment_ShouldReturnCreated() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().message("New Comment").memberId(1L).postId(1L).build();
        Member member = Member.builder().id(1L).build();
        Post post = Post.builder().id(1L).build();
        Comment savedComment = Comment.builder().id(1L).message("New Comment").member(member).post(post).build();

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentService.save(any(Comment.class))).thenReturn(savedComment);

        mockMvc.perform(post("/api/v1/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.message").value("New Comment"));
    }

    @Test
    void replyToComment_ShouldReturnCreated() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().message("Reply").memberId(1L).postId(1L).build();
        Member member = Member.builder().id(1L).build();
        Post post = Post.builder().id(1L).build();
        Comment parentComment = Comment.builder().id(1L).parentCommentId(null).build();
        Comment savedReply = Comment.builder().id(2L).message("Reply").member(member).post(post).parentCommentId(null).build();

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentService.findById(1L)).thenReturn(Optional.of(parentComment));
        when(commentService.save(any(Comment.class))).thenReturn(savedReply);

        mockMvc.perform(post("/api/v1/comments/1/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.message").value("Reply"));
    }

    @Test
    void updateComment_ShouldReturnUpdated() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().message("Updated").memberId(1L).postId(1L).build();
        Comment existingComment = Comment.builder().id(1L).message("Old").build();
        Comment updatedComment = Comment.builder().id(1L).message("Updated").build();

        when(commentService.findById(1L)).thenReturn(Optional.of(existingComment));
        when(commentService.save(any(Comment.class))).thenReturn(updatedComment);

        mockMvc.perform(put("/api/v1/comments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated"));
    }

    @Test
    void deleteComment_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/comments/1"))
                .andExpect(status().isNoContent());
    }
}
