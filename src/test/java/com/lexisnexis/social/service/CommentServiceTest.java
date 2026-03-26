package com.lexisnexis.social.service;

import com.lexisnexis.social.model.Comment;
import com.lexisnexis.social.repository.CommentRepository;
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
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    @Test
    void findAll_ShouldReturnListOfComments() {
        Comment comment1 = Comment.builder().id(1L).message("Comment 1").build();
        Comment comment2 = Comment.builder().id(2L).message("Comment 2").build();
        when(commentRepository.findAll()).thenReturn(Arrays.asList(comment1, comment2));

        List<Comment> result = commentService.findAll();

        assertEquals(2, result.size());
        verify(commentRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnComment_WhenFound() {
        Comment comment = Comment.builder().id(1L).message("Comment 1").build();
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));

        Optional<Comment> result = commentService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Comment 1", result.get().getMessage());
        verify(commentRepository, times(1)).findById(1L);
    }

    @Test
    void save_ShouldReturnSavedComment() {
        Comment comment = Comment.builder().message("New Comment").build();
        Comment savedComment = Comment.builder().id(1L).message("New Comment").build();
        when(commentRepository.save(comment)).thenReturn(savedComment);

        Comment result = commentService.save(comment);

        assertNotNull(result.getId());
        assertEquals("New Comment", result.getMessage());
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    void deleteById_ShouldCallRepositoryDelete() {
        Long commentId = 1L;
        doNothing().when(commentRepository).deleteById(commentId);

        commentService.deleteById(commentId);

        verify(commentRepository, times(1)).deleteById(commentId);
    }
}
