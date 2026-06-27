package com.papertrail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Workplace(
        String id,
        String name,
        String datasetName
) {
    public static Workplace fromDataset(String datasetId, String datasetName) {
        String slug = datasetName != null ? datasetName.replace("workplace_", "") : datasetId;
        String displayName = slug.replace("-", " ").replace("_", " ");
        return new Workplace(datasetId, displayName, datasetName);
    }
}
