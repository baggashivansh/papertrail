package com.papertrail.service;

import com.papertrail.dto.CogneeDataset;
import com.papertrail.dto.CogneeSearchResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

class InMemoryMemoryStore {

    private final Map<String, CogneeDataset> datasets = new ConcurrentHashMap<>();
    private final Map<String, List<Entry>> entriesByDataset = new ConcurrentHashMap<>();
    private final String userPrefix;

    InMemoryMemoryStore(String userPrefix) {
        this.userPrefix = userPrefix;
    }

    void remember(String data, String datasetName) {
        CogneeDataset dataset = datasets.computeIfAbsent(datasetName, name ->
                new CogneeDataset(UUID.randomUUID().toString(), name));
        entriesByDataset
                .computeIfAbsent(dataset.id(), id -> new ArrayList<>())
                .add(new Entry(UUID.randomUUID().toString(), data));
    }

    String recall(String query, List<String> datasetNames) {
        List<Entry> matches = findEntries(datasetNames, query);
        if (matches.isEmpty()) {
            return "I couldn't find anything in your memories yet.";
        }
        return matches.stream()
                .map(Entry::text)
                .collect(Collectors.joining("\n\n"));
    }

    List<CogneeSearchResponse.SearchResult> recallChunks(String query, List<String> datasetNames) {
        return findEntries(datasetNames, query).stream()
                .map(entry -> new CogneeSearchResponse.SearchResult(
                        entry.text(),
                        "chunk",
                        "CHUNKS",
                        1.0,
                        null,
                        datasetNames.isEmpty() ? null : datasetNames.getFirst(),
                        null
                ))
                .toList();
    }

    List<CogneeDataset> listDatasets() {
        return datasets.values().stream()
                .filter(d -> d.name() != null && d.name().startsWith(userPrefix))
                .toList();
    }

    void forgetDataset(String datasetId) {
        CogneeDataset dataset = datasets.values().stream()
                .filter(d -> datasetId.equals(d.id()) || datasetId.equals(d.name()))
                .findFirst()
                .orElse(null);
        if (dataset != null) {
            datasets.remove(dataset.name());
            entriesByDataset.remove(dataset.id());
        }
    }

    void forgetEntry(String datasetId, String dataId) {
        List<Entry> entries = entriesByDataset.get(datasetId);
        if (entries != null) {
            entries.removeIf(e -> dataId.equals(e.id()));
        }
    }

    void forgetAll() {
        listDatasets().forEach(d -> forgetDataset(d.id()));
    }

    private List<Entry> findEntries(List<String> datasetNames, String query) {
        String needle = query == null ? "" : query.toLowerCase(Locale.ROOT);
        List<Entry> all = new ArrayList<>();

        for (CogneeDataset dataset : datasets.values()) {
            if (!datasetNames.isEmpty() && !datasetNames.contains(dataset.name()) && !datasetNames.contains(dataset.id())) {
                continue;
            }
            all.addAll(entriesByDataset.getOrDefault(dataset.id(), List.of()));
        }

        List<Entry> userEntries = all.stream()
                .filter(e -> !e.text().startsWith("Workplace memory initialized"))
                .toList();

        if (userEntries.isEmpty()) {
            return List.of();
        }

        if (needle.isBlank() || needle.contains("all journal")) {
            return userEntries;
        }

        List<String> terms = List.of(needle.split("\\W+")).stream()
                .filter(t -> t.length() > 2)
                .filter(t -> !List.of("what", "happened", "with", "the", "and", "for", "that", "this", "from", "about").contains(t))
                .toList();

        List<Entry> matched = userEntries.stream()
                .filter(e -> {
                    String text = e.text().toLowerCase(Locale.ROOT);
                    return terms.stream().anyMatch(text::contains);
                })
                .toList();

        return matched.isEmpty() ? userEntries : matched;
    }

    private record Entry(String id, String text) {}
}
