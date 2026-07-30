package com.valka.nakama.community.repository;

import com.valka.nakama.community.entity.CommunityJoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CommunityJoinRequestRepository extends JpaRepository<CommunityJoinRequest, UUID> {
}
