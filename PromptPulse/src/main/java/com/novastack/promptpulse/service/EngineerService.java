
package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EngineerService {

    private final EngineerRepository engineerRepository;

    public EngineerService(EngineerRepository engineerRepository) {
        this.engineerRepository = engineerRepository;
    }

    public List<EngineerResponse> getAllEngineers() {
        return engineerRepository.findAll()
                .stream()
                .map(engineer -> new EngineerResponse(
                        engineer.getId(),
                        engineer.getFullName(),
                        engineer.getTeam(),
                        engineer.getMonthlyTokenLimit(),
                        engineer.isActive()
                ))
                .toList();
    }
}

