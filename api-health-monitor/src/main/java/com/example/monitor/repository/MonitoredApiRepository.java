package com.example.monitor.repository;

import com.example.monitor.model.MonitoredApi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonitoredApiRepository extends JpaRepository<MonitoredApi, Long> {
    // You can add custom finders here if needed, e.g., finding by name
    // Optional<MonitoredApi> findByName(String name);
}