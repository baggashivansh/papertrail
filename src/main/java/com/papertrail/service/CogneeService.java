package com.papertrail.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.papertrail.dto.CogneeDataset;
import com.papertrail.dto.CogneeSearchResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CogneeService {

    private final WebClient cogneeClient;

    public CogneeService(WebClient cogneeWebClient) {
        this.cogneeClient = cogneeWebClient;
    }

    public void remember(String data, String datasetName) {
        Map<String, Object> body = Map.of(
                "data", data,
                "datasetName", datasetName
        );
        cogneeClient.post()
                .uri("/api/v1/remember")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public void improve(String feedback, String datasetName) {
        Map<String, Object> body = Map.of(
                "data", feedback,
                "datasetName", datasetName,
                "type", "feedback"
        );
        cogneeClient.post()
                .uri("/api/v1/remember/entry")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();
    }

    public String recall(String query, List<String> datasets) {
        Map<String, Object> body = new HashMap<>();
        body.put("query", query);
        body.put("search_type", "GRAPH_COMPLETION");
        body.put("datasets", datasets);
        body.put("include_references", false);

        try {
            JsonNode response = cogneeClient.post()
                    .uri("/api/v1/recall")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return extractAnswer(response);
        } catch (WebClientResponseException e) {
            JsonNode fallback = cogneeClient.post()
                    .uri("/api/v1/search")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
            return extractAnswer(fallback);
        }
    }

    public List<CogneeSearchResponse.SearchResult> recallChunks(String query, List<String> datasets) {
        Map<String, Object> body = Map.of(
                "query", query,
                "search_type", "CHUNKS",
                "datasets", datasets,
                "top_k", 20
        );

        JsonNode response = cogneeClient.post()
                .uri("/api/v1/search")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        return parseResults(response);
    }

    public List<CogneeDataset> listDatasets() {
        List<CogneeDataset> datasets = cogneeClient.get()
                .uri("/api/v1/datasets")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<CogneeDataset>>() {})
                .block();

        return datasets != null ? datasets : List.of();
    }

    public void forgetDataset(String datasetId) {
        cogneeClient.delete()
                .uri("/api/v1/datasets/{datasetId}", datasetId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void forgetEntry(String datasetId, String dataId) {
        cogneeClient.delete()
                .uri("/api/v1/datasets/{datasetId}/data/{dataId}", datasetId, dataId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void forgetAll() {
        List<CogneeDataset> datasets = listDatasets();
        for (CogneeDataset dataset : datasets) {
            if (dataset.name() != null && dataset.name().startsWith("workplace_")) {
                forgetDataset(dataset.id());
            }
        }
    }

    public static String toDatasetName(String workplaceSlug) {
        String slug = workplaceSlug.toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        return "workplace_" + slug;
    }

    private String extractAnswer(JsonNode response) {
        if (response == null) {
            return "I couldn't find anything in your memories yet.";
        }
        if (response.has("answer") && !response.get("answer").isNull()) {
            return response.get("answer").asText();
        }
        if (response.isArray() && !response.isEmpty()) {
            JsonNode first = response.get(0);
            if (first.has("text")) {
                return first.get("text").asText();
            }
            if (first.has("content")) {
                return first.get("content").asText();
            }
        }
        if (response.has("results") && response.get("results").isArray() && !response.get("results").isEmpty()) {
            JsonNode first = response.get("results").get(0);
            if (first.has("text")) {
                return first.get("text").asText();
            }
        }
        return "I couldn't find a clear answer in your memories. Try logging more details first.";
    }

    private List<CogneeSearchResponse.SearchResult> parseResults(JsonNode response) {
        if (response == null) {
            return List.of();
        }
        JsonNode array = response.isArray() ? response : response.get("results");
        if (array == null || !array.isArray()) {
            return List.of();
        }
        return java.util.stream.StreamSupport.stream(array.spliterator(), false)
                .map(node -> new CogneeSearchResponse.SearchResult(
                        textOrNull(node, "text"),
                        textOrNull(node, "kind"),
                        textOrNull(node, "search_type"),
                        node.has("score") && !node.get("score").isNull() ? node.get("score").asDouble() : null,
                        textOrNull(node, "dataset_id"),
                        textOrNull(node, "dataset_name"),
                        null
                ))
                .toList();
    }

    private String textOrNull(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull() ? node.get(field).asText() : null;
    }
}
