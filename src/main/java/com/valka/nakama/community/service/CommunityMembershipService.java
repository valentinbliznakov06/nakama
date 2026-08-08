package com.valka.nakama.community.service;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityInvitation;
import com.valka.nakama.community.entity.CommunityJoinRequest;
import com.valka.nakama.community.entity.CommunityMembership;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface CommunityMembershipService {
    CommunityMembership save(CommunityMembership build);

    CommunityMembership joinCommunity(Community community, UUID userId, CommunityJoinRequest request);
    CommunityMembership joinCommunity(CommunityInvitation invitation);

    @Transactional
    void leaveCommunity(CommunityMembership membership);

    @Transactional
    void removeMember(CommunityMembership userMembership, CommunityMembership otherMembership);

    boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId);
    void deleteById(UUID id);

    CommunityMembership findByCommunityIdAndUserId(UUID communityId, UUID userId);

    @Transactional
    CommunityMembership joinCommunity(Community community, UUID userId);

    void createOwnerMembership(Community savedCommunity, UUID userId);
}
