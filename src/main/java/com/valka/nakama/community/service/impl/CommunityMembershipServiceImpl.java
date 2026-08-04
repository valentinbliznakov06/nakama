package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityJoinRequest;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityJoinRequestStatus;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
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

    @Override
    @Transactional
    public CommunityMembership joinCommunity(Community community, UUID userId, CommunityJoinRequest request){

        boolean isApproved = request.getStatus() == CommunityJoinRequestStatus.APPROVED;

        if(!isApproved){
            throw new IllegalArgumentException("Not approved request");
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
    public void leaveCommunity(CommunityMembership membership){
        if(membership.getRole() != CommunityMemberRole.OWNER){
            communityMembershipRepository.delete(membership);
        }else{
            if(communityMembershipRepository.countByCommunityIdAndRole(membership.getCommunity().getId(), membership.getRole()) <= 1){
                throw new IllegalArgumentException("No other owner");
            }

            communityMembershipRepository.delete(membership);
        }
    }

    @Transactional
    @Override
    public void removeMember(CommunityMembership userMembership, CommunityMembership otherMembership){
        boolean hasPermission = userMembership.getRole() == CommunityMemberRole.OWNER
                || userMembership.getRole() == CommunityMemberRole.ADMIN;

        if (!hasPermission) {
            throw new IllegalStateException("You do not have permission to remove members");
        }

        if (userMembership.getId().equals(otherMembership.getId())) {
            throw new IllegalArgumentException("You cannot remove yourself this way");
        }

        communityMembershipRepository.delete(otherMembership);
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
