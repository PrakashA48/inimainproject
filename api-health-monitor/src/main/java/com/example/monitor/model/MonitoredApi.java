package com.example.monitor.model;

import lombok.Data;
import javax.persistence.*;

@Entity
@Data
public class MonitoredApi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String url;
    private String method; // GET, POST
    
    // Manual thresholds (fallback)
    private int timeoutThresholdMs = 5000; 
    
    // AI Status
    private boolean isPredictiveAlertEnabled = true;
}