package com.papertrail.dto;

import jakarta.validation.constraints.NotBlank;

public record EntryCorrectionRequest(
        @NotBlank String workplaceId,
        @NotBlank String correction
) {}
