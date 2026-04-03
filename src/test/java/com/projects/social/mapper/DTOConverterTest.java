package com.projects.social.mapper;

import com.projects.social.dto.CommentDTO;
import com.projects.social.dto.MemberDTO;
import com.projects.social.dto.PostDTO;
import com.projects.social.model.Comment;
import com.projects.social.model.Member;
import com.projects.social.model.Post;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DTOConverterTest {

    private final MemberConverter memberConverter = new MemberConverter();
    private final PostConverter postConverter = new PostConverter();
    private final CommentConverter commentConverter = new CommentConverter();
    private final DTOConverterImpl dtoConverter = new DTOConverterImpl(List.of(memberConverter, postConverter, commentConverter));

    @Test
    void testFullHierarchyMapping() {
        Member member = Member.builder()
                .id(1L)
                .name("John")
                .email("john@example.com")
                .build();

        Post post = Post.builder()
                .id(10L)
                .message("Hello")
                .member(member)
                .createdDate(LocalDateTime.now())
                .build();

        Comment comment = Comment.builder()
                .id(100L)
                .message("Nice")
                .member(member)
                .post(post)
                .createdDate(LocalDateTime.now())
                .build();

        post.setComments(List.of(comment));
        member.setPosts(List.of(post));

        MemberDTO memberDTO = dtoConverter.convert(member);

        assertNotNull(memberDTO);
        assertEquals(1L, memberDTO.getId());
        assertEquals("John", memberDTO.getName());
        assertEquals(1, memberDTO.getPosts().size());

        PostDTO postDTO = memberDTO.getPosts().get(0);
        assertEquals(10L, postDTO.getId());
        assertEquals("Hello", postDTO.getMessage());
        assertEquals(1L, postDTO.getMemberId());
        assertEquals(1, postDTO.getComments().size());

        CommentDTO commentDTO = postDTO.getComments().get(0);
        assertEquals(100L, commentDTO.getId());
        assertEquals("Nice", commentDTO.getMessage());
        assertEquals(1L, commentDTO.getMemberId());
        assertEquals(10L, commentDTO.getPostId());
    }

    @Test
    void testSupports() {
        assertTrue(memberConverter.supports(new Member()));
        assertTrue(postConverter.supports(new Post()));
        assertTrue(commentConverter.supports(new Comment()));
        assertFalse(memberConverter.supports(new Post()));
    }

    @Test
    void testNullEntity() {
        assertNull(dtoConverter.convert(null));
    }

    @Test
    void testUnsupportedEntity() {
        assertThrows(IllegalArgumentException.class, () -> dtoConverter.convert("String entity"));
    }
}
