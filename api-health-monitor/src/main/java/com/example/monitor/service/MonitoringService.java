package com.example.monitor.service;

import com.example.monitor.model.ApiHealthLog;
import com.example.monitor.model.MonitoredApi;
import com.example.monitor.repository.ApiHealthLogRepository;
import com.example.monitor.repository.MonitoredApiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MonitoringService {

    @Autowired private MonitoredApiRepository apiRepository;
    @Autowired private ApiHealthLogRepository logRepository;
    @Autowired private AnomalyDetectionService anomalyService;

    private final RestTemplate restTemplate;

    public MonitoringService(RestTemplateBuilder builder) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(2))
                .setReadTimeout(Duration.ofSeconds(2))
                .build();
    }

    @Scheduled(fixedRate = 5000)
    public void checkApiHealth() {
        List<MonitoredApi> apis = apiRepository.findAll();
        for (MonitoredApi api : apis) {
            performCheck(api);
        }
    }

    private void performCheck(MonitoredApi api) {
        ApiHealthLog log = new ApiHealthLog();
        log.setApi(api);

        // --- FIX: Set both Timestamp and String Display Time ---
        LocalDateTime now = LocalDateTime.now();
        log.setTimestamp(now);
        log.setDisplayTime(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        // -----------------------------------------------------

        long start = System.currentTimeMillis();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0");
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    api.getUrl(), HttpMethod.GET, entity, String.class);

            log.setResponseTimeMs(System.currentTimeMillis() - start);
            log.setStatusCode(response.getStatusCodeValue());
            log.setSuccess(response.getStatusCode().is2xxSuccessful());

            System.err.println("✅ " + api.getName() + " -> " + log.getResponseTimeMs() + "ms");

        } catch (Exception e) {
            log.setResponseTimeMs(System.currentTimeMillis() - start);
            log.setSuccess(false);
            log.setStatusCode(500);

            String errorMsg = e.getClass().getSimpleName() + ": " + e.getMessage();
            if (errorMsg.length() > 250) errorMsg = errorMsg.substring(0, 250) + "...";
            log.setAnomalyReason(errorMsg);

            System.err.println("❌ " + api.getName() + " -> FAILED");
        }

        if (log.isSuccess()) {
            List<ApiHealthLog> history = logRepository.findTop50ByApiIdOrderByTimestampDesc(api.getId());
            String anomaly = anomalyService.detectAnomaly(log.getResponseTimeMs(), history);
            if (anomaly != null) {
                log.setAnomaly(true);
                log.setAnomalyReason(anomaly);
            }
        }
        logRepository.save(log);
    }
}