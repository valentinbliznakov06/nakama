package com.valka.nakama.community.service;

import com.valka.nakama.community.entity.Community;

import java.util.Optional;
import java.util.UUID;

public interface CommunityService {
    Community findById(UUID communityId);
}
