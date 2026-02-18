package com.example.monitor.service;

import com.example.monitor.model.ApiHealthLog;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnomalyDetectionService {

    // Simple AI: Detects outliers using Z-Score (Standard Deviation)
    public String detectAnomaly(long currentLatency, List<ApiHealthLog> history) {
        if (history.size() < 10) return null; // Need data to learn patterns

        List<Long> latencies = history.stream()
                .map(ApiHealthLog::getResponseTimeMs)
                .collect(Collectors.toList());

        double mean = calculateMean(latencies);
        double stdDev = calculateStdDev(latencies, mean);

        // Z-Score Formula: (X - Mean) / StdDev
        // If Z > 3, it's a 99.7% statistical outlier
        if (stdDev > 0) {
            double zScore = (currentLatency - mean) / stdDev;
            if (zScore > 3.0) {
                return String.format("High Latency Anomaly! (%.2f ms > Normal range %.2f)", 
                        (double)currentLatency, mean + (3 * stdDev));
            }
        }

        return null;
    }

    // Predictive AI: Simple Linear Regression to forecast failure
    public String predictFailure(List<ApiHealthLog> history) {
        if (history.size() < 5) return null;

        // Check the trend of the last 5 checks
        double[] x = {1, 2, 3, 4, 5}; // Time steps
        double[] y = new double[5]; // Latencies
        
        for(int i=0; i<5; i++) {
            y[i] = history.get(i).getResponseTimeMs(); // Assuming history is sorted desc, need to reverse or handle index
        }

        double slope = calculateSlope(x, y);
        
        if (slope > 50) { // Latency increasing by >50ms per check
            return "Warning: Performance Degrading Rapidly! Potential outage imminent.";
        }
        return null;
    }

    private double calculateMean(List<Long> data) {
        return data.stream().mapToLong(val -> val).average().orElse(0.0);
    }

    private double calculateStdDev(List<Long> data, double mean) {
        double temp = 0;
        for (long a : data) temp += (a - mean) * (a - mean);
        return Math.sqrt(temp / data.size());
    }

    private double calculateSlope(double[] x, double[] y) {
        int n = x.length;
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            sumX += x[i];
            sumY += y[i];
            sumXY += x[i] * y[i];
            sumXX += x[i] * x[i];
        }
        return (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
    }
}