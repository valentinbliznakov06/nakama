package com.valka.nakama.community.service;

import com.valka.nakama.community.entity.CommunityMembership;

import java.util.UUID;

public interface CommunityMembershipService {
    CommunityMembership save(CommunityMembership build);

    void deleteById(UUID id);
}
