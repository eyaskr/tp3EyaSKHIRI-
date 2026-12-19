package com.novastack.promptpulse.dto;

public class UsageRequest {

    private Long engineerId;
    private Long modelId;
    private Integer inputTokens;
    private Integer outputTokens;
    private String purpose;

    public UsageRequest() {
    }

    public UsageRequest(Long engineerId, Long modelId,
                        Integer inputTokens, Integer outputTokens,
                        String purpose) {
        this.engineerId = engineerId;
        this.modelId = modelId;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.purpose = purpose;
    }

    public Long getEngineerId() {
        return engineerId;
    }

    public Long getModelId() {
        return modelId;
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
}

