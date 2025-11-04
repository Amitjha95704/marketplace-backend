package com.project.marketplace.dto.request;

import com.project.marketplace.entity.Application.ApplicationStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {

    @NotNull
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
}