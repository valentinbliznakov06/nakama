package com.valka.nakama.community.repository;

import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommunityMembershipRepository extends JpaRepository<CommunityMembership, UUID> {
    boolean existsByCommunityIdAndUserId(UUID communityId, UUID userId);

    Optional<CommunityMembership> findByCommunityIdAndUserId(UUID communityId, UUID userId);
    Long countByCommunityIdAndRole(UUID communityId, CommunityMemberRole role);
}
