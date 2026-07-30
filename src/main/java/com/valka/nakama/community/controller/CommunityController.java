package com.valka.nakama.community.controller;

import bg.senpai.common.config.MemberData;
import com.valka.nakama.community.dto.CommunityDTO;
import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.dto.GetMyCommunityRequestDTO;
import com.valka.nakama.community.dto.UpdateCommunityRequestDTO;
import com.valka.nakama.community.facade.CommunityFacade;
import com.valka.nakama.community.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/community")
public class CommunityController {
    private final CommunityService communityService;
    private final CommunityFacade facade;

    @PostMapping
    public ResponseEntity<?> createCommunity(@AuthenticationPrincipal MemberData memberData, CreateCommunityRequestDTO dto){
        CommunityDTO communityDTO = CommunityDTO.from(facade.createCommunityWorkflow(dto, memberData.getUserId()));

        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(communityDTO.getId())
                .toUri();

        return ResponseEntity.created(location).body(communityDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommunityDTO> getCommunity(@PathVariable UUID communityId){
        return ResponseEntity.ok(
                CommunityDTO.from(communityService.findById(communityId))
        );
    }

    @GetMapping
    public ResponseEntity<GetMyCommunityRequestDTO> getMyCommunities(
            @AuthenticationPrincipal MemberData memberData,
            @RequestParam(defaultValue = "0", required = false) int page,
            @RequestParam(defaultValue = "5", required = false) int size){

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 5));
        return ResponseEntity.ok(
                communityService.getMyCommunities(memberData.getUserId(), pageable)
        );
    }

    @PatchMapping("/{communityId}")
    public ResponseEntity<CommunityDTO> updateCommunity(
            @AuthenticationPrincipal MemberData memberData,
            @PathVariable UUID communityId,
            @RequestBody UpdateCommunityRequestDTO dto){

        return ResponseEntity.ok(
                CommunityDTO.from(communityService.updateCommunity(memberData.getUserId(), communityId, dto))
        );
    }

}
