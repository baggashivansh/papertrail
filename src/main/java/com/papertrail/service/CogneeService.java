package com.papertrail.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.papertrail.dto.CogneeDataset;
import com.papertrail.dto.CogneeSearchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CogneeService {

    private final WebClient cogneeClient;
    private final boolean mockMode;
    private final UserContext userContext;
    private final Map<UUID, InMemoryMemoryStore> memoryStores = new ConcurrentHashMap<>();

    public CogneeService(
            @Autowired(required = false) WebClient cogneeWebClient,
            @Value("${cognee.mock-mode:false}") boolean mockMode,
            UserContext userContext) {
        this.cogneeClient = cogneeWebClient;
        this.mockMode = mockMode;
        this.userContext = userContext;
    }

    public void remember(String data, String datasetName) {
        if (mockMode) {
            store().remember(data, datasetName);
            return;
        }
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
        if (mockMode) {
            store().remember("[correction] " + feedback, datasetName);
            return;
        }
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
        if (mockMode) {
            return store().recall(query, datasets);
        }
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
        if (mockMode) {
            return store().recallChunks(query, datasets);
        }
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
        String prefix = userPrefix(userContext.requireUserId());
        if (mockMode) {
            return store().listDatasets();
        }
        List<CogneeDataset> datasets = cogneeClient.get()
                .uri("/api/v1/datasets")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<CogneeDataset>>() {})
                .block();

        if (datasets == null) {
            return List.of();
        }
        return datasets.stream()
                .filter(d -> d.name() != null && d.name().startsWith(prefix))
                .toList();
    }

    public void forgetDataset(String datasetId) {
        if (mockMode) {
            store().forgetDataset(datasetId);
            return;
        }
        cogneeClient.delete()
                .uri("/api/v1/datasets/{datasetId}", datasetId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void forgetEntry(String datasetId, String dataId) {
        if (mockMode) {
            store().forgetEntry(datasetId, dataId);
            return;
        }
        cogneeClient.delete()
                .uri("/api/v1/datasets/{datasetId}/data/{dataId}", datasetId, dataId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public void forgetAllForUser() {
        if (mockMode) {
            store().forgetAll();
            return;
        }
        listDatasets().forEach(d -> forgetDataset(d.id()));
    }

    public static String userPrefix(UUID userId) {
        return "u_" + userId.toString().replace("-", "");
    }

    public static String toDatasetName(UUID userId, String workplaceSlug) {
        String slug = workplaceSlug.toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
        String prefix = userPrefix(userId) + "_wp_";
        if (slug.startsWith(prefix)) {
            return slug;
        }
        if (slug.startsWith("workplace_")) {
            slug = slug.substring("workplace_".length());
        }
        return prefix + slug;
    }

    private InMemoryMemoryStore store() {
        UUID userId = userContext.requireUserId();
        return memoryStores.computeIfAbsent(userId, id -> new InMemoryMemoryStore(userPrefix(id)));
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
