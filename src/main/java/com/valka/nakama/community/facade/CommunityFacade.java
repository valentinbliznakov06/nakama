package com.valka.nakama.community.facade;

import com.valka.nakama.community.dto.CreateCommunityJoinRequestDTO;
import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityInvitation;
import com.valka.nakama.community.entity.CommunityJoinRequest;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityInvitationStatus;
import com.valka.nakama.community.enums.CommunityJoinRequestStatus;
import com.valka.nakama.community.repository.CommunityJoinRequestRepository;
import com.valka.nakama.community.service.CommunityInvitationService;
import com.valka.nakama.community.service.CommunityJoinRequestService;
import com.valka.nakama.community.service.CommunityService;
import com.valka.nakama.community.service.CommunityMembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CommunityFacade {

    private final CommunityService communityService;
    private final CommunityMembershipService communityMembershipService;
    private final CommunityJoinRequestService communityJoinRequestService;
    private final CommunityInvitationService communityInvitationService;

    @Transactional
    public Community createCommunityWorkflow(CreateCommunityRequestDTO dto, UUID userId) {

        Community savedCommunity = communityService.createCommunity(dto, userId);

        communityMembershipService.createOwnerMembership(savedCommunity, userId);

        return savedCommunity;
    }

    @Transactional
    public CommunityMembership joinCommunityWorkflow(UUID communityId, UUID userId) {
        Community community = communityService.findById(communityId);

        return communityMembershipService.joinCommunity(community, userId);
    }

    @Transactional
    public CommunityJoinRequest createJoinRequest(UUID userId, UUID communityId, CreateCommunityJoinRequestDTO dto){
        Community community = communityService.findById(communityId);

        return communityJoinRequestService.createJoinRequest(userId,community, dto);
    }

    @Transactional
    public CommunityJoinRequest updateJoinRequestWorkflow(UUID userId, UUID communityId, UUID requestId, CommunityJoinRequestStatus status){
        CommunityMembership membership = communityMembershipService.findByCommunityIdAndUserId(communityId, userId);

        CommunityJoinRequest communityJoinRequest = communityJoinRequestService.updateJoinRequest(membership, requestId, status);

        if (communityJoinRequest.getStatus() == CommunityJoinRequestStatus.APPROVED) {
            Community community = communityJoinRequest.getCommunity();
            communityMembershipService.joinCommunity(community, communityJoinRequest.getRequestorId(), communityJoinRequest);
        }

        return communityJoinRequest;
    }

    public void removeMember(UUID userId, UUID communityId, UUID memberId){
        CommunityMembership userMembership = communityMembershipService
                .findByCommunityIdAndUserId(communityId, userId);

        CommunityMembership otherMembership = communityMembershipService
                .findByCommunityIdAndUserId(communityId, memberId);

        communityMembershipService.removeMember(userMembership, otherMembership);

    }

    public void leaveCommunity(UUID communityId, UUID userId){
        CommunityMembership membership = communityMembershipService.findByCommunityIdAndUserId(communityId, userId);

        communityMembershipService.leaveCommunity(membership);
    }

    public CommunityInvitation createInvitationFlow(UUID userId, UUID invitedUserId, UUID targetCommunityId){
        CommunityMembership user = communityMembershipService.findByCommunityIdAndUserId(userId, targetCommunityId);
        boolean isInvitedUserAlreadyInThisCommunity = communityMembershipService.existsByCommunityIdAndUserId(targetCommunityId, invitedUserId);
        Community community = communityService.findById(targetCommunityId);

        return communityInvitationService.createInvitation(user, invitedUserId, community, isInvitedUserAlreadyInThisCommunity);
    }

    public void updateInvitation(UUID invitationId, CommunityInvitationStatus status){
        CommunityInvitation invitation = communityInvitationService.updateCommunityInvitation(invitationId, status);
        communityMembershipService.joinCommunity(invitation);
    }
}
