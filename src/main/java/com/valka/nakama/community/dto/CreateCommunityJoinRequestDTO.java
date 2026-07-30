package com.valka.nakama.community.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCommunityJoinRequestDTO {

    @NotBlank(message = "Message cannot be empty")
    @Size(max = 500, message = "Message cannot be longer than 500 characters")
    private String message;
}
