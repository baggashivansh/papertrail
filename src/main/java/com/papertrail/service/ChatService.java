package com.papertrail.service;

import com.papertrail.dto.ChatRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final CogneeService cogneeService;

    public ChatService(CogneeService cogneeService) {
        this.cogneeService = cogneeService;
    }

    public String ask(ChatRequest request) {
        String datasetName = CogneeService.toDatasetName(request.workplaceId());
        return cogneeService.recall(request.message(), List.of(datasetName));
    }
}
