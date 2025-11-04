package com.project.marketplace.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InviteRequest {
    @NotNull
    private Long projectId;
}
