package com.example.monitor.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
public class ApiHealthLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private MonitoredApi api;

    private LocalDateTime timestamp;
    private String displayTime; // "12:45:01" format

    private int statusCode;
    private long responseTimeMs;
    private boolean success;
    private boolean isAnomaly;

    @Column(length = 1000)
    private String anomalyReason;
}