package com.projects.social.controller;

import com.projects.social.dto.CommentDTO;
import com.projects.social.exceptions.GlobalExceptionHandler;
import com.projects.social.exceptions.ResourceNotFoundException;
import tools.jackson.databind.ObjectMapper;
import com.projects.social.model.Comment;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.MemberRepository;
import com.projects.social.repository.PostRepository;
import com.projects.social.service.CommentService;
import org.junit.jupiter.api.Test;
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
        mockMvc = MockMvcBuilders.standaloneSetup(commentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getAllComments_ShouldReturnList() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().id(1L).message("Comment 1").build();
        when(commentService.findAll()).thenReturn(Arrays.asList(commentDTO));

        mockMvc.perform(get("/api/v1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Comment 1"));
    }

    @Test
    void getCommentById_ShouldReturnComment_WhenExists() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().id(1L).message("Comment 1").build();
        when(commentService.findById(1L)).thenReturn(commentDTO);

        mockMvc.perform(get("/api/v1/comments/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Comment 1"));
    }

    @Test
    void createComment_ShouldReturnCreated() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().message("New Comment").memberId(1L).postId(1L).build();
        CommentDTO savedComment = CommentDTO.builder().id(1L).message("New Comment").memberId(1L).postId(1L).build();
        when(commentService.save(any(CommentDTO.class))).thenReturn(savedComment);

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
        CommentDTO savedReply = CommentDTO.builder().id(2L).message("Reply").memberId(1L).postId(1L).parentCommentId(1L).build();

        when(commentService.replyToComment(any(CommentDTO.class))).thenReturn(savedReply);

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
        CommentDTO existingComment = CommentDTO.builder().id(1L).message("Old").memberId(1L).postId(1L).build();
        CommentDTO updatedComment = CommentDTO.builder().id(1L).message("Updated").memberId(1L).postId(1L).build();

        when(commentService.findById(1L)).thenReturn(existingComment);
        when(commentService.save(any(CommentDTO.class))).thenReturn(updatedComment);

        mockMvc.perform(put("/api/v1/comments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Updated"));
    }

    @Test
    void createComment_ShouldReturnBadRequest_WhenMessageIsMissing() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().memberId(1L).postId(1L).build();

        mockMvc.perform(post("/api/v1/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void replyToComment_ShouldReturnNotFound_WhenParentCommentMissing() throws Exception {
        CommentDTO commentDTO = CommentDTO.builder().message("Reply").memberId(1L).postId(1L).build();
        
        when(commentService.replyToComment(any(CommentDTO.class))).thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(post("/api/v1/comments/1/reply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commentDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteComment_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/comments/1"))
                .andExpect(status().isNoContent());
    }
}
