package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.dto.CreateCommunityJoinRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityJoinRequest;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityJoinRequestStatus;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.facade.CommunityFacade;
import com.valka.nakama.community.repository.CommunityJoinRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CommunityJoinRequestServiceImpl {
    private final CommunityJoinRequestRepository repository;

    public CommunityJoinRequest createJoinRequest(UUID userId, Community community, CreateCommunityJoinRequestDTO dto){
        if(community.getJoinPolicy() != CommunityJoinPolicy.APPROVAL_REQUIRED){
            throw new IllegalArgumentException("the join policy of the community is other");
        }

        CommunityJoinRequest communityJoinRequest = CommunityJoinRequest.builder()
                .message(dto.getMessage())
                .requestorId(userId)
                .community(community)
                .status(CommunityJoinRequestStatus.PENDING)
                .build();

        return repository.save(communityJoinRequest);
    }

    @Transactional
    public CommunityJoinRequest updateJoinRequest(CommunityMembership member, UUID requestId, CommunityJoinRequestStatus status){
        if(member.getRole() != CommunityMemberRole.ADMIN){
            throw new IllegalArgumentException("Only admin can do shit");
        }

        CommunityJoinRequest jr = repository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("No req"));

        if(member.getCommunity().getId() != jr.getCommunity().getId()){
            throw new IllegalArgumentException("Can;t decide for other communities");
        }

        jr.setStatus(status);

        return jr;
    }
}
