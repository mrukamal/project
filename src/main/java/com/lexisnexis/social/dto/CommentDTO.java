package com.lexisnexis.social.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentDTO {
    private Long id;
    private Long parentCommentId;
    private LocalDateTime createdDate;
    private String message;
    private Long memberId;
    private Long postId;
}
