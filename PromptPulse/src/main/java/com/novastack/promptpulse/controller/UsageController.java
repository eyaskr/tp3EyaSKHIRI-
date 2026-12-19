package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.UsageRequest;
import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.service.UsageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usages")
public class UsageController {

    private final UsageService usageService;

    public UsageController(UsageService usageService) {
        this.usageService = usageService;
    }

    // Get all usage records
    @GetMapping
    public List<UsageResponse> getAllUsages() {
        return usageService.getAllUsages();
    }

    // Create a new usage record
    @PostMapping
    public ResponseEntity<UsageResponse> createUsage(
            @RequestBody UsageRequest request) {

        UsageLog savedUsage = usageService.recordUsage(
                request.getEngineerId(),
                request.getModelId(),
                request.getInputTokens(),
                request.getOutputTokens(),
                request.getPurpose()
        );

        UsageResponse response = new UsageResponse(
                savedUsage.getId(),
                savedUsage.getEngineer().getFullName(),
                savedUsage.getModel().getModelName(),
                savedUsage.getInputTokens(),
                savedUsage.getOutputTokens(),
                savedUsage.getPurpose(),
                savedUsage.getUsedAt()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}

