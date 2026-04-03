package com.projects.social.mapper;

import com.projects.social.dto.CommentDTO;
import com.projects.social.model.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentConverter implements EntityConverter<Comment, CommentDTO> {
    @Override
    public CommentDTO map(Comment entity, DTOConverter root) {
        return CommentDTO.builder()
                .id(entity.getId())
                .message(entity.getMessage())
                .createdDate(entity.getCreatedDate())
                .parentCommentId(entity.getParentCommentId())
                .memberId(entity.getMember() != null ? entity.getMember().getId() : null)
                .postId(entity.getPost() != null ? entity.getPost().getId() : null)
                .build();
    }

    @Override
    public boolean supports(Object entity) {
        return entity instanceof Comment;
    }
}
