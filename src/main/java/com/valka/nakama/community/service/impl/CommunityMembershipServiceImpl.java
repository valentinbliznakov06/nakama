package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import com.valka.nakama.community.repository.CommunityMembershipRepository;
import com.valka.nakama.community.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CommunityMembershipServiceImpl {

    private final CommunityService communityService;
    private final CommunityMembershipRepository communityMembershipRepository;

    @Transactional
    public CommunityMembership joinCommunity(UUID communityId, UUID userId){
        Community community = communityService.findById(communityId);

        if (community.getJoinPolicy() != CommunityJoinPolicy.OPEN) {
            throw new IllegalStateException("Community is not open for direct joining");
        }

        if(communityMembershipRepository.existsByCommunityIdAndUserId(communityId, userId)){
            throw new IllegalArgumentException("User is already a member");
        }

        CommunityMembership membership = CommunityMembership.builder()
                .community(community)
                .userId(userId)
                .role(CommunityMemberRole.MEMBER)
                .status(CommunityMemberStatus.ACTIVE)
                .build();

        return communityMembershipRepository.save(membership);
    }

    @Transactional
    public void leaveCommunity(UUID communityId, UUID userId){
        Community community = communityService.findById(communityId);
        CommunityMembership membership = communityMembershipRepository.findByCommunityIdAndUserId(communityId, userId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Either u left long ago or u js were not there ")
                );

        if(membership.getRole() != CommunityMemberRole.OWNER){
            communityMembershipRepository.delete(membership);
        }else{
            if(communityMembershipRepository.countByCommunityIdAndRole(communityId, membership.getRole()) <= 1){
                throw new IllegalArgumentException("No other owner");
            }

            communityMembershipRepository.delete(membership);
        }
    }

    @Transactional
    public void removeMember(UUID communityId, UUID userId, UUID memberId){

            CommunityMembership userMembership = communityMembershipRepository
                    .findByCommunityIdAndUserId(communityId, userId)
                    .orElseThrow(
                            () -> new IllegalArgumentException("No such membership")
                    );

            if(userMembership.getRole() == CommunityMemberRole.ADMIN && !userMembership.getId().equals(memberId)){
                communityMembershipRepository.delete(communityMembershipRepository
                        .findByCommunityIdAndUserId(communityId, memberId)
                        .orElseThrow(
                                () -> new IllegalArgumentException("No such membership")
                        ));
            }
    }
}
