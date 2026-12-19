
package com.novastack.promptpulse.dto;

public class QuotaResponse {

    private Long engineerId;
    private Integer consumedTokens;
    private Integer remainingQuota;
    private Double usagePercentage;
    private String status;

    public QuotaResponse(Long engineerId, Integer consumedTokens,
                         Integer remainingQuota, Double usagePercentage,
                         String status) {
        this.engineerId = engineerId;
        this.consumedTokens = consumedTokens;
        this.remainingQuota = remainingQuota;
        this.usagePercentage = usagePercentage;
        this.status = status;
    }

    public Long getEngineerId() {
        return engineerId;
    }

    public Integer getConsumedTokens() {
        return consumedTokens;
    }

    public Integer getRemainingQuota() {
        return remainingQuota;
    }

    public Double getUsagePercentage() {
        return usagePercentage;
    }

    public String getStatus() {
        return status;
    }
}
