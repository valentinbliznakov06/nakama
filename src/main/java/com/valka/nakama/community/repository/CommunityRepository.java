package com.valka.nakama.community.repository;

import com.valka.nakama.community.entity.Community;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CommunityRepository extends JpaRepository<Community, UUID> {
    boolean existsByName(String name);
    Page<Community> findByOwnerId(UUID userId, Pageable pageable);
    Optional<Community> findByOwnerIdAndName(UUID userId, String name);
}
