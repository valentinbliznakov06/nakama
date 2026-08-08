package com.valka.nakama.community.service;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityInvitation;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityInvitationStatus;

import java.util.UUID;

public interface CommunityInvitationService {
    CommunityInvitation createInvitation(CommunityMembership user, UUID invitedUserId, Community community, boolean isInvitedUserAlreadyInThisCommunity);
    CommunityInvitation updateCommunityInvitation(UUID id, CommunityInvitationStatus status);

}
