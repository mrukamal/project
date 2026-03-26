package com.lexisnexis.social.controller;

import tools.jackson.databind.ObjectMapper;
import com.lexisnexis.social.dto.MemberDTO;
import com.lexisnexis.social.model.Member;
import com.lexisnexis.social.service.MemberService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MemberControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private MemberController memberController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(memberController).build();
    }

    @Test
    void getAllMembers_ShouldReturnList() throws Exception {
        Member member = Member.builder().id(1L).name("John").email("john@example.com").build();
        when(memberService.findAll()).thenReturn(Arrays.asList(member));

        mockMvc.perform(get("/api/v1/members"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    @Test
    void getMemberById_ShouldReturnMember_WhenExists() throws Exception {
        Member member = Member.builder().id(1L).name("John").email("john@example.com").build();
        when(memberService.findById(1L)).thenReturn(Optional.of(member));

        mockMvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void getMemberById_ShouldReturnNotFound_WhenNotExists() throws Exception {
        when(memberService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/members/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createMember_ShouldReturnCreated() throws Exception {
        MemberDTO memberDTO = MemberDTO.builder().name("John").email("john@example.com").build();
        Member savedMember = Member.builder().id(1L).name("John").email("john@example.com").build();
        when(memberService.save(any(Member.class))).thenReturn(savedMember);

        mockMvc.perform(post("/api/v1/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(memberDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void createMember_ShouldReturnBadRequest_WhenInvalid() throws Exception {
        MemberDTO memberDTO = MemberDTO.builder().name("").email("").build();

        mockMvc.perform(post("/api/v1/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(memberDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateMember_ShouldReturnUpdated() throws Exception {
        MemberDTO memberDTO = MemberDTO.builder().name("John Updated").email("john@example.com").build();
        Member existingMember = Member.builder().id(1L).name("John").email("john@example.com").build();
        Member updatedMember = Member.builder().id(1L).name("John Updated").email("john@example.com").build();
        
        when(memberService.findById(1L)).thenReturn(Optional.of(existingMember));
        when(memberService.save(any(Member.class))).thenReturn(updatedMember);

        mockMvc.perform(put("/api/v1/members/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(memberDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Updated"));
    }

    @Test
    void deleteMember_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/members/1"))
                .andExpect(status().isNoContent());
    }
}
