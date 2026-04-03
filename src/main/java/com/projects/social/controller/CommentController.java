package com.projects.social.controller;

import com.projects.social.dto.CommentDTO;
import com.projects.social.exceptions.MissingParameterException;
import com.projects.social.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    @GetMapping
    public List<CommentDTO> getAllComments() {
        return commentService.findAll();
    }

    @GetMapping("/{id}")
    public CommentDTO getCommentById(@PathVariable Long id) {
        return commentService.findById(id);
    }

    @PostMapping
    public ResponseEntity<CommentDTO> createComment(@RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        return new ResponseEntity<>(commentService.save(commentDTO), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/reply")
    public ResponseEntity<CommentDTO> replyToComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        commentDTO.setParentCommentId(id);
        return new ResponseEntity<>(commentService.replyToComment(commentDTO), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public CommentDTO updateComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        CommentDTO found = commentService.findById(id);
        found.setMessage(commentDTO.getMessage());
        return commentService.save(found);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteById(id);
    }

    private void validateCommentDTO(CommentDTO commentDTO) {
        if (!StringUtils.hasText(commentDTO.getMessage())) {
            throw new MissingParameterException("Message is required");
        }
        if (commentDTO.getMemberId() == null) {
            throw new MissingParameterException("MemberId is required");
        }
        if (commentDTO.getPostId() == null) {
            throw new MissingParameterException("PostId is required");
        }
    }
}
