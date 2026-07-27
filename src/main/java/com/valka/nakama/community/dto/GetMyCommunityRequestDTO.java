package com.valka.nakama.community.dto;

import bg.senpai.common.dtos.PageResponseDTO;
import com.valka.nakama.community.entity.Community;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
public class GetMyCommunityRequestDTO extends PageResponseDTO {
    private List<CommunityDTO> communityDTOS;

    public GetMyCommunityRequestDTO(Page<Community> page, List<CommunityDTO> communityDTOS) {
        super(page);
        this.communityDTOS = communityDTOS;
    }
}
