package com.valka.nakama.community.service;

import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.dto.GetMyCommunityRequestDTO;
import com.valka.nakama.community.dto.UpdateCommunityRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface CommunityService {
    @Transactional
    Community updateCommunity(UUID userId, UUID communityId, UpdateCommunityRequestDTO dto);

    Community findById(UUID communityId);

    @Transactional
    Community createCommunity(CreateCommunityRequestDTO dto, UUID userId);

    @Transactional(readOnly = true)
    Community getCommunityById(UUID communityId);

    @Transactional(readOnly = true)
    GetMyCommunityRequestDTO getMyCommunities(UUID ownerId, Pageable pageable);

    @Transactional(readOnly = true)
    boolean existByCommunityId(UUID communityId);

}
