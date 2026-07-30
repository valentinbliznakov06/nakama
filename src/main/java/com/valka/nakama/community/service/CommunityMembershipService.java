package com.valka.nakama.community.service;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface CommunityMembershipService {
    CommunityMembership save(CommunityMembership build);
    boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId);
    void deleteById(UUID id);

    CommunityMembership findByCommunityIdAndUserId(UUID communityId, UUID userId);

    @Transactional
    CommunityMembership joinCommunity(Community community, UUID userId);

    @Transactional
    void leaveCommunity(Community community, UUID userId);

    @Transactional
    void removeMember(UUID communityId, UUID userId, UUID memberId);

    void createOwnerMembership(Community savedCommunity, UUID userId);
}
