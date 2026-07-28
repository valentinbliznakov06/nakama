package com.valka.nakama.community.dto;

import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityStatus;
import com.valka.nakama.community.enums.CommunityVisibility;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class UpdateCommunityRequestDTO {
    private Optional<@Size(min = 3, max = 50) String> name;

    private Optional<@Size(max = 500) String> description;

    private Optional<UUID> ownerId;

    private Optional<CommunityVisibility> visibility;

    private Optional<CommunityJoinPolicy> joinPolicy;

    private Optional<CommunityStatus> status;

    private Optional<MultipartFile> image;
}