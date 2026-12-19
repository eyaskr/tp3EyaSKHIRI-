package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.UsageResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.model.LlmModel;
import com.novastack.promptpulse.model.UsageLog;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.LlmModelRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageService {

    private final EngineerRepository engineerRepository;
    private final LlmModelRepository llmModelRepository;
    private final UsageLogRepository usageLogRepository;

    public UsageService(
            EngineerRepository engineerRepository,
            LlmModelRepository llmModelRepository,
            UsageLogRepository usageLogRepository) {

        this.engineerRepository = engineerRepository;
        this.llmModelRepository = llmModelRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional
    public UsageLog recordUsage(
            Long engineerId,
            Long modelId,
            Integer inputTokens,
            Integer outputTokens,
            String purpose) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Engineer not found"));

        LlmModel model = llmModelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Model not found"));

        if (!engineer.isActive()) {
            throw new IllegalArgumentException("Engineer is not active");
        }

        if (inputTokens < 0 || outputTokens < 0) {
            throw new IllegalArgumentException("Tokens must be positive");
        }

        UsageLog usageLog = new UsageLog();
        usageLog.setEngineer(engineer);
        usageLog.setModel(model);
        usageLog.setInputTokens(inputTokens);
        usageLog.setOutputTokens(outputTokens);
        usageLog.setPurpose(purpose);
        usageLog.setUsedAt(LocalDateTime.now());

        return usageLogRepository.save(usageLog);
    }

    public List<UsageResponse> getAllUsages() {
        return usageLogRepository.findAll()
                .stream()
                .map(usage -> new UsageResponse(
                        usage.getId(),
                        usage.getEngineer().getFullName(),
                        usage.getModel().getProvider(),
                        usage.getInputTokens(),
                        usage.getOutputTokens(),
                        usage.getPurpose(),
                        usage.getUsedAt()
                ))
                .toList();
    }

    public QuotaResponse getEngineerQuota(Long engineerId) {

        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Engineer not found"));

        Long consumedTokens = usageLogRepository
                .getMonthlyTokenConsumption(engineerId);

        Integer monthlyLimit = engineer.getMonthlyTokenLimit();

        Long remainingQuota = monthlyLimit.longValue() - consumedTokens;

        Double usagePercentage =
                (consumedTokens * 100.0) / monthlyLimit;

        String status;

        if (usagePercentage >= 100) {
            status = "Quota reached";
        } else if (usagePercentage >= 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(
                engineerId,
                consumedTokens.intValue(),
                remainingQuota.intValue(),
                usagePercentage,
                status
        );
    }
}
