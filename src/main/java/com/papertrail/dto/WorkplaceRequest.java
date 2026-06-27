package com.papertrail.dto;

import jakarta.validation.constraints.NotBlank;

public record WorkplaceRequest(
        @NotBlank String name
) {}
