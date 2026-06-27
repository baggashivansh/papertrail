package com.papertrail.controller;

import com.papertrail.dto.ApiResponse;
import com.papertrail.service.WorkplaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final WorkplaceService workplaceService;

    public AccountController(WorkplaceService workplaceService) {
        this.workplaceService = workplaceService;
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteAll() {
        workplaceService.forgetAll();
        return ResponseEntity.ok(ApiResponse.ok("All memories deleted", null));
    }
}
