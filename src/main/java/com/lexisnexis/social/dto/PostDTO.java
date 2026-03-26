package com.lexisnexis.social.dto;

import com.lexisnexis.social.model.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostDTO {
    private Long id;
    private String message;
    private LocalDateTime createdDate;
    private Long memberId;
    private List<CommentDTO> comments;
}
