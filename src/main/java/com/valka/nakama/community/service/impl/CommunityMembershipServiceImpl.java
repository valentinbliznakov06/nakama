package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import com.valka.nakama.community.facade.CommunityFacade;
import com.valka.nakama.community.repository.CommunityMembershipRepository;
import com.valka.nakama.community.service.CommunityMembershipService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CommunityMembershipServiceImpl implements CommunityMembershipService {
    private final CommunityMembershipRepository communityMembershipRepository;

    @Transactional
    @Override
    public CommunityMembership joinCommunity(Community community, UUID userId){

        if (community.getJoinPolicy() != CommunityJoinPolicy.OPEN) {
            throw new IllegalStateException("Community is not open for direct joining");
        }

        if(communityMembershipRepository.existsByCommunityIdAndUserId(community.getId(), userId)){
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
    @Override
    public void leaveCommunity(Community community, UUID userId){
        CommunityMembership membership = communityMembershipRepository.findByCommunityIdAndUserId(community.getId(), userId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Either u left long ago or u js were not there ")
                );

        if(membership.getRole() != CommunityMemberRole.OWNER){
            communityMembershipRepository.delete(membership);
        }else{
            if(communityMembershipRepository.countByCommunityIdAndRole(community.getId(), membership.getRole()) <= 1){
                throw new IllegalArgumentException("No other owner");
            }

            communityMembershipRepository.delete(membership);
        }
    }

    @Transactional
    @Override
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

    @Override
    public boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId){
        return communityMembershipRepository.existsByCommunityIdAndUserId(communityId, userId);
    }

    public CommunityMembership save(CommunityMembership build){
        return communityMembershipRepository.save(build);
    }

    public CommunityMembership findByCommunityIdAndUserId(UUID communityId, UUID userId){
        return communityMembershipRepository.findByCommunityIdAndUserId(communityId, userId).orElseThrow(() -> new IllegalArgumentException("No such entity ig"));
    }

    public void deleteById(UUID id){
        communityMembershipRepository.deleteById(id);
    }

    @Transactional
    @Override
    public void createOwnerMembership(Community savedCommunity, UUID userId) {
        CommunityMembership membership = CommunityMembership.builder()
                .community(savedCommunity)
                .userId(userId)
                .role(CommunityMemberRole.OWNER)
                .status(CommunityMemberStatus.ACTIVE)
                .build();

        communityMembershipRepository.save(membership);
    }
}
