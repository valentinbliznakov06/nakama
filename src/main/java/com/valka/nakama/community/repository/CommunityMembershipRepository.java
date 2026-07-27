package com.valka.nakama.community.repository;

import com.valka.nakama.community.entity.CommunityMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CommunityMembershipRepository extends JpaRepository<CommunityMembership, UUID> {
    boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId);
}
