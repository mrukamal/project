package com.projects.social.service;

import com.projects.social.dto.CommentDTO;
import com.projects.social.exceptions.ResourceNotFoundException;
import com.projects.social.mapper.DTOConverter;
import com.projects.social.model.Comment;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.CommentRepository;
import com.projects.social.repository.MemberRepository;
import com.projects.social.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final MemberRepository memberRepository;
    private final PostRepository postRepository;
    private final DTOConverter dtoConverter;

    public List<CommentDTO> findAll() {
        return commentRepository.findAll().stream().map(dtoConverter::<CommentDTO>convert).toList();
    }

    public CommentDTO findById(Long id) {
        return commentRepository.findById(id)
                .map(dtoConverter::<CommentDTO>convert)
                .orElseThrow(() -> new ResourceNotFoundException("Comment " + id + " does not exist"));
    }

    @Transactional
    public CommentDTO save(CommentDTO commentDTO) {
        // validations
        Member member = memberRepository.findById(commentDTO.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member " + commentDTO.getMemberId() + " does not exist"));
        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post " + commentDTO.getPostId() + " does not exist"));
        Comment comment = Comment.builder()
                .member(member)
                .post(post)
                .parentCommentId(commentDTO.getParentCommentId())
                .message(commentDTO.getMessage())
                .build();

        return dtoConverter.convert(commentRepository.save(comment));
    }

    @Transactional
    public CommentDTO replyToComment(CommentDTO commentDTO) {
        // validations
        Comment parentComment = commentRepository.findById(commentDTO.getParentCommentId())
                .orElseThrow(() -> new ResourceNotFoundException("Comment " + commentDTO.getParentCommentId() + " does not exist"));
        Member member = memberRepository.findById(commentDTO.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member " + commentDTO.getMemberId() + " does not exist"));
        Post post = postRepository.findById(commentDTO.getPostId()).orElseThrow(() -> new ResourceNotFoundException("Post " + commentDTO.getPostId() + " does not exist"));

        Comment comment = Comment.builder()
                .parentCommentId(parentComment.getId())
                .message(commentDTO.getMessage())
                .member(member)
                .post(post)
                .build();
        return dtoConverter.convert(commentRepository.save(comment));
    }

    @Transactional
    public void deleteById(Long id) {
        commentRepository.deleteById(id);
    }
}
