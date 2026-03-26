package com.lexisnexis.social.controller;

import com.lexisnexis.social.dto.CommentDTO;
import com.lexisnexis.social.model.Comment;
import com.lexisnexis.social.model.Member;
import com.lexisnexis.social.model.Post;
import com.lexisnexis.social.repository.MemberRepository;
import com.lexisnexis.social.repository.PostRepository;
import com.lexisnexis.social.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final MemberRepository memberRepository;
    private final PostRepository postRepository;

    @GetMapping
    public List<CommentDTO> getAllComments() {
        return commentService.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public CommentDTO getCommentById(@PathVariable Long id) {
        return commentService.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
    }

    @PostMapping
    public ResponseEntity<CommentDTO> createComment(@RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        
        Member member = memberRepository.findById(commentDTO.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
        
        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        Comment comment = Comment.builder()
                .message(commentDTO.getMessage())
                .member(member)
                .post(post)
                .parentCommentId(commentDTO.getParentCommentId())
                .build();
        
        return new ResponseEntity<>(convertToDTO(commentService.save(comment)), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/reply")
    public ResponseEntity<CommentDTO> replyToComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        Member member = memberRepository.findById(commentDTO.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));

        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        Comment parentComment = commentService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The comment you are trying to reply to does not exist"));

        Comment comment = Comment.builder()
                .message(commentDTO.getMessage())
                .member(member)
                .post(post)
                .parentCommentId(parentComment.getId())
                .build();

        return new ResponseEntity<>(convertToDTO(commentService.save(comment)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public CommentDTO updateComment(@PathVariable Long id, @RequestBody CommentDTO commentDTO) {
        validateCommentDTO(commentDTO);
        
        Comment comment = commentService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
        
        comment.setMessage(commentDTO.getMessage());
        comment.setParentCommentId(commentDTO.getParentCommentId());
        
        return convertToDTO(commentService.save(comment));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteById(id);
    }

    private CommentDTO convertToDTO(Comment comment) {
        return CommentDTO.builder()
                .id(comment.getId())
                .message(comment.getMessage())
                .createdDate(comment.getCreatedDate())
                .parentCommentId(comment.getParentCommentId())
                .memberId(comment.getMember() != null ? comment.getMember().getId() : null)
                .postId(comment.getPost() != null ? comment.getPost().getId() : null)
                .build();
    }

    private void validateCommentDTO(CommentDTO commentDTO) {
        if (!StringUtils.hasText(commentDTO.getMessage())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message is required");
        }
        if (commentDTO.getMemberId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MemberId is required");
        }
        if (commentDTO.getPostId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "PostId is required");
        }
    }
}
