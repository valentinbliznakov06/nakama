package com.valka.nakama.community.service;

import com.valka.nakama.community.dto.CreateCommunityJoinRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityJoinRequest;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinRequestStatus;

import java.util.UUID;

public interface CommunityJoinRequestService {
    Community findByIf(UUID communityId);
    CommunityJoinRequest createJoinRequest(UUID userId, Community community, CreateCommunityJoinRequestDTO dto);
    CommunityJoinRequest updateJoinRequest(CommunityMembership member, UUID requestId, CommunityJoinRequestStatus status);
}
