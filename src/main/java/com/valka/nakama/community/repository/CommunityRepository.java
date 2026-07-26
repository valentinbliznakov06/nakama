package com.valka.nakama.community.repository;

import com.valka.nakama.community.entity.Community;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CommunityRepository extends JpaRepository<Community, UUID> {
    boolean existsByName(String name);
}
