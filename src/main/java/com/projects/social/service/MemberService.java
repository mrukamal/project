package com.projects.social.service;

import com.projects.social.dto.MemberDTO;
import com.projects.social.exceptions.ResourceNotFoundException;
import com.projects.social.mapper.DTOConverter;
import com.projects.social.model.Member;
import com.projects.social.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final DTOConverter dtoConverter;

    public List<MemberDTO> findAll() {
        return memberRepository.findAll().stream().map(dtoConverter::<MemberDTO>convert).toList();
    }

    public MemberDTO findById(Long id) {
        return memberRepository.findById(id).map(dtoConverter::<MemberDTO>convert)
                .orElseThrow(() -> new ResourceNotFoundException("Member with id " + id + " not found" ));
    }

    @Transactional
    public MemberDTO save(Member member) {
        Member saved = memberRepository.save(member);
        return dtoConverter.convert(saved);
    }

    @Transactional
    public void deleteById(Long id) {
        memberRepository.deleteById(id);
    }
}
