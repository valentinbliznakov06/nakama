package com.valka.nakama.community.dto;

import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityStatus;
import com.valka.nakama.community.enums.CommunityVisibility;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class CommunityDTO {
    private UUID id;
    private UUID ownerId;
    private String description;
    private String imageUrl;
    private CommunityVisibility visibility;
    private CommunityJoinPolicy joinPolicy;
    private CommunityStatus status;
}
