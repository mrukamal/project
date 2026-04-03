package com.projects.social.mapper;

import com.projects.social.dto.PostDTO;
import com.projects.social.model.Post;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

@Component
public class PostConverter implements EntityConverter<Post, PostDTO> {
    @Override
    public PostDTO map(Post entity, DTOConverter root) {
        return PostDTO.builder()
                .id(entity.getId())
                .message(entity.getMessage())
                .memberId(entity.getMember() != null ? entity.getMember().getId() : null)
                .comments(Optional.ofNullable(entity.getComments()).orElse(Collections.emptyList()).stream().map(root::<com.projects.social.dto.CommentDTO>convert).toList())
                .createdDate(entity.getCreatedDate())
                .build();
    }

    @Override
    public boolean supports(Object entity) {
        return entity instanceof Post;
    }
}
