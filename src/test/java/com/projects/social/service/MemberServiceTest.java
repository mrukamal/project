package com.projects.social.service;

import com.projects.social.dto.MemberDTO;
import com.projects.social.exceptions.ResourceNotFoundException;
import com.projects.social.mapper.DTOConverter;
import com.projects.social.model.Member;
import com.projects.social.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private DTOConverter dtoConverter;

    @InjectMocks
    private MemberService memberService;

    @Test
    void findAll_ShouldReturnListOfMembers() {
        Member member1 = Member.builder().id(1L).name("User 1").email("user1@example.com").posts(new java.util.ArrayList<>()).build();
        Member member2 = Member.builder().id(2L).name("User 2").email("user2@example.com").posts(new java.util.ArrayList<>()).build();
        when(memberRepository.findAll()).thenReturn(Arrays.asList(member1, member2));

        MemberDTO dto1 = MemberDTO.builder().id(1L).name("User 1").build();
        MemberDTO dto2 = MemberDTO.builder().id(2L).name("User 2").build();
        when(dtoConverter.<MemberDTO>convert(member1)).thenReturn(dto1);
        when(dtoConverter.<MemberDTO>convert(member2)).thenReturn(dto2);

        List<MemberDTO> result = memberService.findAll();

        assertEquals(2, result.size());
        assertEquals("User 1", result.get(0).getName());
        verify(memberRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnMember_WhenFound() {
        Member member = Member.builder().id(1L).name("User 1").email("user1@example.com").posts(new java.util.ArrayList<>()).build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        MemberDTO dto = MemberDTO.builder().id(1L).name("User 1").build();
        when(dtoConverter.<MemberDTO>convert(member)).thenReturn(dto);

        MemberDTO result = memberService.findById(1L);

        assertNotNull(result);
        assertEquals("User 1", result.getName());
        verify(memberRepository, times(1)).findById(1L);
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> memberService.findById(1L));
        verify(memberRepository, times(1)).findById(1L);
    }

    @Test
    void save_ShouldReturnSavedMember() {
        Member member = Member.builder().name("User 1").email("user1@example.com").posts(new java.util.ArrayList<>()).build();
        Member savedMember = Member.builder().id(1L).name("User 1").email("user1@example.com").posts(new java.util.ArrayList<>()).build();
        when(memberRepository.save(member)).thenReturn(savedMember);

        MemberDTO dto = MemberDTO.builder().id(1L).name("User 1").build();
        when(dtoConverter.convert(savedMember)).thenReturn(dto);

        MemberDTO result = memberService.save(member);

        assertNotNull(result.getId());
        assertEquals("User 1", result.getName());
        verify(memberRepository, times(1)).save(member);
    }

    @Test
    void deleteById_ShouldCallRepositoryDelete() {
        Long memberId = 1L;
        doNothing().when(memberRepository).deleteById(memberId);

        memberService.deleteById(memberId);

        verify(memberRepository, times(1)).deleteById(memberId);
    }
}
