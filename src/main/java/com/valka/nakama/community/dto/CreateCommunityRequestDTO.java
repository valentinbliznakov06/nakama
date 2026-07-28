package com.valka.nakama.community.dto;

import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityVisibility;
import com.valka.nakama.community.service.CommunityService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
public class CreateCommunityRequestDTO {

    @NotBlank
    @Size(min = 3, max = 50)
    private String name;

    @Size(max = 500)
    private String description;

    private CommunityVisibility visibility;

    private CommunityJoinPolicy joinPolicy;

    private MultipartFile image;
}
