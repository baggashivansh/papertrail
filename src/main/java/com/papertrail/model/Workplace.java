package com.papertrail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Workplace(
        String id,
        String name,
        String datasetName
) {
    public static Workplace fromDataset(String datasetId, String datasetName) {
        String slug = datasetName != null ? datasetName : datasetId;
        if (slug.contains("_wp_")) {
            slug = slug.substring(slug.lastIndexOf("_wp_") + 4);
        } else if (slug.startsWith("workplace_")) {
            slug = slug.substring("workplace_".length());
        }
        String displayName = slug.replace("-", " ").replace("_", " ");
        return new Workplace(datasetId, displayName, datasetName);
    }
}
