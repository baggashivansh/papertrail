package com.papertrail.dto;

import jakarta.validation.constraints.NotBlank;

public record EntryRequest(
        @NotBlank String workplaceId,
        @NotBlank String content,
        String occurredAt
) {}
