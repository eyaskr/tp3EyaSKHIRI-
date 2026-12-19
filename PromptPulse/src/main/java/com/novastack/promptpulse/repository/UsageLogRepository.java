package com.novastack.promptpulse.repository;

import com.novastack.promptpulse.model.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {
    @Query("""
    SELECT COALESCE(SUM(u.inputTokens + u.outputTokens), 0)
    FROM UsageLog u
    WHERE u.engineer.id = :engineerId
    AND MONTH(u.usedAt) = MONTH(CURRENT_DATE)
    AND YEAR(u.usedAt) = YEAR(CURRENT_DATE)
""")
    Long getMonthlyTokenConsumption(@Param("engineerId") Long engineerId);
}