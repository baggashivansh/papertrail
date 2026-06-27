package com.papertrail.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CogneeSearchResponse(
        String answer,
        List<SearchResult> results
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SearchResult(
            String text,
            String kind,
            String searchType,
            Double score,
            String datasetId,
            String datasetName,
            Map<String, Object> metadata
    ) {}
}
