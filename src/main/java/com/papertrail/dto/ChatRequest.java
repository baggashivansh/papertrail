package com.papertrail.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
        @NotBlank String workplaceId,
        @NotBlank String message
) {}
