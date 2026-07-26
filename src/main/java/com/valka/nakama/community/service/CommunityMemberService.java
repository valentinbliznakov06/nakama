package com.valka.nakama.community.service;

import com.valka.nakama.community.dto.CreateCommunityMemberRequestDTO;
import com.valka.nakama.community.entity.CommunityMember;

import java.util.UUID;

public interface CommunityMemberService {
    CommunityMember createMember(CommunityMember member);
    CommunityMember createMember(UUID userId);
    CommunityMember findByUserId(UUID userId);
    CommunityMember save(CommunityMember member);
}
