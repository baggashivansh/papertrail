package com.papertrail.controller;

import com.papertrail.dto.ApiResponse;
import com.papertrail.dto.WorkplaceRequest;
import com.papertrail.model.Workplace;
import com.papertrail.service.WorkplaceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workplaces")
public class WorkplaceController {

    private final WorkplaceService workplaceService;

    public WorkplaceController(WorkplaceService workplaceService) {
        this.workplaceService = workplaceService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Workplace>> create(@Valid @RequestBody WorkplaceRequest request) {
        Workplace workplace = workplaceService.create(request.name());
        return ResponseEntity.ok(ApiResponse.ok(workplace));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Workplace>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(workplaceService.list()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> forget(@PathVariable String id) {
        workplaceService.forget(id);
        return ResponseEntity.ok(ApiResponse.ok("Workplace memory deleted", null));
    }
}
