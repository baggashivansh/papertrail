package com.papertrail.service;

import com.papertrail.dto.CogneeSearchResponse;
import com.papertrail.dto.EntryRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntryService {

    private final CogneeService cogneeService;
    private final DatasetAccessService datasetAccess;

    public EntryService(CogneeService cogneeService, DatasetAccessService datasetAccess) {
        this.cogneeService = cogneeService;
        this.datasetAccess = datasetAccess;
    }

    public void logEntry(EntryRequest request) {
        String datasetName = datasetAccess.resolveDatasetName(request.workplaceId());
        String content = request.content();
        if (request.occurredAt() != null && !request.occurredAt().isBlank()) {
            content = content + " (occurred: " + request.occurredAt() + ")";
        }
        cogneeService.remember(content, datasetName);
    }

    public List<CogneeSearchResponse.SearchResult> listEntries(String workplaceId) {
        String datasetName = datasetAccess.resolveDatasetName(workplaceId);
        return cogneeService.recallChunks("all journal entries and workplace events", List.of(datasetName));
    }

    public void correctEntry(String entryId, String workplaceId, String correction) {
        datasetAccess.requireOwnedDatasetOrThrow(workplaceId);
        String datasetName = datasetAccess.resolveDatasetName(workplaceId);
        String feedback = "Correction for entry " + entryId + ": " + correction;
        cogneeService.improve(feedback, datasetName);
    }

    public void deleteEntry(String workplaceId, String entryId) {
        var dataset = datasetAccess.requireOwnedDataset(workplaceId);
        if (dataset != null) {
            cogneeService.forgetEntry(dataset.id(), entryId);
        }
    }
}
