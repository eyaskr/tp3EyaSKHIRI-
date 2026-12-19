package com.novastack.promptpulse.dto;

import java.time.LocalDateTime;

public class UsageResponse {

    private Long id;
    private String engineerName;
    private String modelName;
    private Integer inputTokens;
    private Integer outputTokens;
    private String purpose;
    private LocalDateTime usedAt;

    public UsageResponse(Long id, String engineerName, String modelName,
                         Integer inputTokens, Integer outputTokens,
                         String purpose, LocalDateTime usedAt) {
        this.id = id;
        this.engineerName = engineerName;
        this.modelName = modelName;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.purpose = purpose;
        this.usedAt = usedAt;
    }

    public Long getId() {
        return id;
    }

    public String getEngineerName() {
        return engineerName;
    }

    public String getModelName() {
        return modelName;
    }

    public Integer getInputTokens() {
        return inputTokens;
    }

    public Integer getOutputTokens() {
        return outputTokens;
    }

    public String getPurpose() {
        return purpose;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }
}
