package com.projects.social.repository;

import com.projects.social.model.Member;
import com.projects.social.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findPostByMember(Member member);
}
