package com.projects.social.service;

import com.projects.social.exceptions.ResourceNotFoundException;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import com.projects.social.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    public List<Post> findAll() {
        return postRepository.findAll();
    }

    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }

    public List<Post> findPostsByMemberId(Long memberId) {
        validateMember(memberId);
        Member member = Member.builder().id(memberId).build();
        return postRepository.findPostByMember(member);
    }

    @Transactional
    public Post save(Post post) {
        return postRepository.save(post);
    }

    @Transactional
    public void deleteById(Long id) {
        postRepository.deleteById(id);
    }

    private void validateMember(Long memberId) {
        postRepository.findById(memberId).orElseThrow(() -> new ResourceNotFoundException("Member with id " + memberId + " does not exist"));
    }
}
