package com.papertrail.controller;

import com.papertrail.dto.*;
import com.papertrail.service.ChatService;
import com.papertrail.service.EntryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/entries")
public class EntryController {

    private final EntryService entryService;

    public EntryController(EntryService entryService) {
        this.entryService = entryService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, String>>> create(@Valid @RequestBody EntryRequest request) {
        entryService.logEntry(request);
        return ResponseEntity.ok(ApiResponse.ok("Entry logged", Map.of("workplaceId", request.workplaceId())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> list(@RequestParam String workplaceId) {
        return ResponseEntity.ok(ApiResponse.ok(entryService.listEntries(workplaceId)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> correct(
            @PathVariable String id,
            @Valid @RequestBody EntryCorrectionRequest request) {
        entryService.correctEntry(id, request.workplaceId(), request.correction());
        return ResponseEntity.ok(ApiResponse.ok("Entry updated", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable String id,
            @RequestParam String workplaceId) {
        entryService.deleteEntry(workplaceId, id);
        return ResponseEntity.ok(ApiResponse.ok("Entry deleted", null));
    }
}
