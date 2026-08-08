package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityInvitation;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityInvitationStatus;
import com.valka.nakama.community.repository.CommunityInvitationRepository;
import com.valka.nakama.community.util.TokenUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommunityInvitationServiceImpl {
    private final CommunityInvitationRepository repository;

    public CommunityInvitation createInvitation(CommunityMembership user, UUID invitedUserId, Community community, boolean isInvitedUserAlreadyInThisCommunity){
        if(isInvitedUserAlreadyInThisCommunity){
            throw new IllegalArgumentException("invited user is already in the community");
        }

        CommunityInvitation invitation = CommunityInvitation.builder()
                .inviterId(user.getUserId())
                .invitedUserId(invitedUserId)
                .community(community)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .token(TokenUtils.generateOpaqueToken())
                .status(CommunityInvitationStatus.PENDING)
                .build();


        return repository.save(invitation);
    }

    public CommunityInvitation updateCommunityInvitation(UUID id, CommunityInvitationStatus status){
        CommunityInvitation invitation = repository.findById(id).orElseThrow(IllegalArgumentException::new);
        invitation.setStatus(status);

        return repository.save(invitation);
    }
}
