package com.papertrail.service;

import com.papertrail.dto.ChatRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final CogneeService cogneeService;
    private final DatasetAccessService datasetAccess;

    public ChatService(CogneeService cogneeService, DatasetAccessService datasetAccess) {
        this.cogneeService = cogneeService;
        this.datasetAccess = datasetAccess;
    }

    public String ask(ChatRequest request) {
        String datasetName = datasetAccess.resolveDatasetName(request.workplaceId());
        return cogneeService.recall(request.message(), List.of(datasetName));
    }
}
