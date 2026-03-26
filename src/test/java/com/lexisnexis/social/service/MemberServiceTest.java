package com.lexisnexis.social.service;

import com.lexisnexis.social.model.Member;
import com.lexisnexis.social.repository.MemberRepository;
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

    @InjectMocks
    private MemberService memberService;

    @Test
    void findAll_ShouldReturnListOfMembers() {
        Member member1 = Member.builder().id(1L).name("User 1").email("user1@example.com").build();
        Member member2 = Member.builder().id(2L).name("User 2").email("user2@example.com").build();
        when(memberRepository.findAll()).thenReturn(Arrays.asList(member1, member2));

        List<Member> result = memberService.findAll();

        assertEquals(2, result.size());
        verify(memberRepository, times(1)).findAll();
    }

    @Test
    void findById_ShouldReturnMember_WhenFound() {
        Member member = Member.builder().id(1L).name("User 1").email("user1@example.com").build();
        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));

        Optional<Member> result = memberService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("User 1", result.get().getName());
        verify(memberRepository, times(1)).findById(1L);
    }

    @Test
    void findById_ShouldReturnEmpty_WhenNotFound() {
        when(memberRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Member> result = memberService.findById(1L);

        assertFalse(result.isPresent());
        verify(memberRepository, times(1)).findById(1L);
    }

    @Test
    void save_ShouldReturnSavedMember() {
        Member member = Member.builder().name("User 1").email("user1@example.com").build();
        Member savedMember = Member.builder().id(1L).name("User 1").email("user1@example.com").build();
        when(memberRepository.save(member)).thenReturn(savedMember);

        Member result = memberService.save(member);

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
