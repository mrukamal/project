package com.lexisnexis.social.controller;

import com.lexisnexis.social.dto.CommentDTO;
import com.lexisnexis.social.dto.PostDTO;
import com.lexisnexis.social.dto.SearchDTO;
import com.lexisnexis.social.model.Comment;
import com.lexisnexis.social.model.Member;
import com.lexisnexis.social.model.Post;
import com.lexisnexis.social.repository.MemberRepository;
import com.lexisnexis.social.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final MemberRepository memberRepository;

    @GetMapping
    public List<PostDTO> getAllPosts() {
        return postService.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    @GetMapping("/{id}")
    public PostDTO getPostById(@PathVariable Long id) {
        return postService.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    @PostMapping("/search")
    public List<PostDTO> getPostsBySearchKey(@RequestBody SearchDTO searchDTO) {
        return postService.findAll().stream()
                .map(this::convertToDTO)
                .filter(postDTO -> postDTO.getMessage().contains(searchDTO.getSearchKey()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<PostDTO> createPost(@RequestBody PostDTO postDTO) {
        validatePostDTO(postDTO);
        Member member = memberRepository.findById(postDTO.getMemberId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member with id " + postDTO.getMemberId() + " not found"));

        Post post = Post.builder()
                .member(member)
                .message(postDTO.getMessage())
                .build();

        return new ResponseEntity<>(convertToDTO(postService.save(post)), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public PostDTO updatePost(@PathVariable Long id, @RequestBody PostDTO postDTO) {
        validatePostDTO(postDTO);
        Post post = postService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));

        post.setMessage(postDTO.getMessage());
        return convertToDTO(postService.save(post));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable Long id) {
        postService.deleteById(id);
    }

    private PostDTO convertToDTO(Post post) {
        return PostDTO.builder()
                .id(post.getId())
                .message(post.getMessage())
                .createdDate(post.getCreatedDate())
                .memberId(post.getMember() != null ? post.getMember().getId() : null)
                .comments(post.getComments() != null ? post.getComments().stream().map(this::convertToDTO).collect(Collectors.toList()) : new ArrayList<>())
                .build();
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

    private void validatePostDTO(PostDTO postDTO) {
        if (!StringUtils.hasText(postDTO.getMessage())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message is required");
        }
        if (postDTO.getMemberId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MemberId is required");
        }
    }
}
