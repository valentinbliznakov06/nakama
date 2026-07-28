package com.valka.nakama.community.dto;

import com.valka.nakama.community.entity.Community;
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

    public static CommunityDTO from(Community community){
        return CommunityDTO
                .builder()
                .id(community.getId())
                .ownerId(community.getOwnerId())
                .status(community.getStatus())
                .description(community.getDescription())
                .visibility(community.getVisibility())
                .joinPolicy(community.getJoinPolicy())
                .imageUrl(community.getImageUrl())
                .build();
    }
}
