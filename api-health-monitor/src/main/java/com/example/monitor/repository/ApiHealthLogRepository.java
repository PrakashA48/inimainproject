package com.example.monitor.repository;

import com.example.monitor.model.ApiHealthLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiHealthLogRepository extends JpaRepository<ApiHealthLog, Long> {

    /**
     * Fetches the 50 most recent logs for a specific API.
     * Used by the AnomalyDetectionService to calculate moving averages and Z-Scores.
     * * @param apiId The ID of the API to analyze
     * @return List of logs, sorted from newest to oldest
     */
    List<ApiHealthLog> findTop50ByApiIdOrderByTimestampDesc(Long apiId);
}