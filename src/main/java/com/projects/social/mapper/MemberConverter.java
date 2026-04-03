package com.projects.social.mapper;

import com.projects.social.dto.MemberDTO;
import com.projects.social.model.Member;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

@Component
public class MemberConverter implements EntityConverter<Member, MemberDTO> {
    @Override
    public MemberDTO map(Member entity, DTOConverter root) {
        return MemberDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .posts(Optional.ofNullable(entity.getPosts()).orElse(Collections.emptyList()).stream().map(root::<com.projects.social.dto.PostDTO>convert).toList())
                .build();
    }

    @Override
    public boolean supports(Object entity) {
        return entity instanceof Member;
    }
}
