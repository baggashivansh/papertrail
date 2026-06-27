package com.papertrail.service;

import com.papertrail.dto.CogneeDataset;
import com.papertrail.dto.CogneeSearchResponse;
import com.papertrail.dto.EntryRequest;
import com.papertrail.model.Workplace;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntryService {

    private final CogneeService cogneeService;

    public EntryService(CogneeService cogneeService) {
        this.cogneeService = cogneeService;
    }

    public void logEntry(EntryRequest request) {
        String datasetName = resolveDatasetName(request.workplaceId());
        String content = request.content();
        if (request.occurredAt() != null && !request.occurredAt().isBlank()) {
            content = content + " (occurred: " + request.occurredAt() + ")";
        }
        cogneeService.remember(content, datasetName);
    }

    public List<CogneeSearchResponse.SearchResult> listEntries(String workplaceId) {
        String datasetName = resolveDatasetName(workplaceId);
        return cogneeService.recallChunks("all journal entries and workplace events", List.of(datasetName));
    }

    public void correctEntry(String entryId, String workplaceId, String correction) {
        String datasetName = resolveDatasetName(workplaceId);
        String feedback = "Correction for entry " + entryId + ": " + correction;
        cogneeService.improve(feedback, datasetName);
    }

    public void deleteEntry(String workplaceId, String entryId) {
        CogneeDataset dataset = findDataset(workplaceId);
        if (dataset != null) {
            cogneeService.forgetEntry(dataset.id(), entryId);
        }
    }

    private String resolveDatasetName(String workplaceId) {
        CogneeDataset dataset = findDataset(workplaceId);
        if (dataset != null && dataset.name() != null) {
            return dataset.name();
        }
        return CogneeService.toDatasetName(workplaceId);
    }

    private CogneeDataset findDataset(String workplaceId) {
        return cogneeService.listDatasets().stream()
                .filter(d -> workplaceId.equals(d.id()) || workplaceId.equals(d.name()))
                .findFirst()
                .orElse(null);
    }
}
