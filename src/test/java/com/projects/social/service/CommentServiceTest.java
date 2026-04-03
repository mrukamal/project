package com.projects.social.service;

import com.projects.social.dto.CommentDTO;
import com.projects.social.mapper.DTOConverter;
import com.projects.social.model.Comment;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.CommentRepository;
import com.projects.social.repository.MemberRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private DTOConverter dtoConverter;

    @InjectMocks
    private CommentService commentService;

    @Test
    void findAll_ShouldReturnListOfComments() {
        Comment comment1 = Comment.builder().id(1L).message("Comment 1").build();
        Comment comment2 = Comment.builder().id(2L).message("Comment 2").build();
        when(commentRepository.findAll()).thenReturn(Arrays.asList(comment1, comment2));

        CommentDTO dto1 = CommentDTO.builder().id(1L).message("Comment 1").build();
        CommentDTO dto2 = CommentDTO.builder().id(2L).message("Comment 2").build();
        when(dtoConverter.<CommentDTO>convert(comment1)).thenReturn(dto1);
        when(dtoConverter.<CommentDTO>convert(comment2)).thenReturn(dto2);

        List<CommentDTO> result = commentService.findAll();

        assertEquals(2, result.size());
        assertEquals("Comment 1", result.get(0).getMessage());
        verify(commentRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnComment_WhenFound() {
        Comment comment = Comment.builder().id(1L).message("Comment 1").build();
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        CommentDTO dto = CommentDTO.builder().id(1L).message("Comment 1").build();
        when(dtoConverter.<CommentDTO>convert(comment)).thenReturn(dto);

        CommentDTO result = commentService.findById(1L);

        assertNotNull(result);
        assertEquals("Comment 1", result.getMessage());
        verify(commentRepository, times(1)).findById(1L);
    }

    @Test
    void save_ShouldReturnSavedComment() {
        Comment comment = Comment.builder().message("New Comment").build();
        Comment savedComment = Comment.builder().id(1L).message("New Comment").build();
        when(memberRepository.findById(any())).thenReturn(Optional.of(new Member()));
        when(postRepository.findById(any())).thenReturn(Optional.of(new Post()));
        when(commentRepository.save(any())).thenReturn(savedComment);

        CommentDTO dto = CommentDTO.builder().id(1L).message("New Comment").build();
        when(dtoConverter.convert(savedComment)).thenReturn(dto);

        CommentDTO result = commentService.save(dto);

        assertNotNull(result.getId());
        assertEquals("New Comment", result.getMessage());
    }

    @Test
    void deleteById_ShouldCallRepositoryDelete() {
        Long commentId = 1L;
        doNothing().when(commentRepository).deleteById(commentId);

        commentService.deleteById(commentId);

        verify(commentRepository, times(1)).deleteById(commentId);
    }

    @Test
    void replyToComment_ShouldReturnCreated() {
        CommentDTO commentDTO = CommentDTO.builder().message("Reply").memberId(1L).postId(1L).parentCommentId(1L).build();
        Member member = Member.builder().id(1L).build();
        Post post = Post.builder().id(1L).build();
        Comment parentComment = Comment.builder().id(1L).build();
        Comment savedReply = Comment.builder().id(2L).message("Reply").member(member).post(post).parentCommentId(1L).build();
        CommentDTO expectedDTO = CommentDTO.builder().id(2L).message("Reply").memberId(1L).postId(1L).parentCommentId(1L).build();

        when(commentRepository.findById(1L)).thenReturn(Optional.of(parentComment));
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(commentRepository.save(any(Comment.class))).thenReturn(savedReply);
        when(dtoConverter.convert(savedReply)).thenReturn(expectedDTO);

        CommentDTO result = commentService.replyToComment(commentDTO);

        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals("Reply", result.getMessage());
        verify(commentRepository).save(any(Comment.class));
    }
}
