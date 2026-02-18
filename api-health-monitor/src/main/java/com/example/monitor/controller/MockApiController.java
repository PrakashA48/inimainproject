package com.example.monitor.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@RestController
@RequestMapping("/mock")
public class MockApiController {

    private final Random random = new Random();

    @GetMapping("/payment")
    public ResponseEntity<String> paymentService() throws InterruptedException {
        System.out.println("🔵 SERVER: Received request for /payment");
        // Fast response (10-50ms)
        Thread.sleep(10 + random.nextInt(40));
        return ResponseEntity.ok("{\"status\": \"authorized\", \"id\": \"tx_12345\"}");
    }

    @GetMapping("/inventory")
    public ResponseEntity<String> inventoryService() throws InterruptedException {
        System.out.println("🔵 SERVER: Received request for /inventory");
        // Variable response (100-300ms)
        Thread.sleep(100 + random.nextInt(200));
        return ResponseEntity.ok("{\"items\": 450, \"warehouse\": \"NY\"}");
    }

    @GetMapping("/legacy")
    public ResponseEntity<String> legacyCrm() throws InterruptedException {
        System.out.println("🔵 SERVER: Received request for /legacy");
        // Slow response (800-1200ms)
        Thread.sleep(800 + random.nextInt(400));
        return ResponseEntity.ok("{\"customer\": \"John Doe\", \"legacy_id\": 999}");
    }

    @GetMapping("/notifications")
    public ResponseEntity<String> notificationService() throws InterruptedException {
        System.out.println("🔵 SERVER: Received request for /notifications");
        Thread.sleep(50 + random.nextInt(100));

        // REDUCED failure rate to 10% (so it's mostly green)
        if (random.nextInt(10) == 0) {
            System.out.println("⚠️ SERVER: Simulating 503 Outage for /notifications");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("{\"error\": \"Simulated Gateway Timeout\"}");
        }
        return ResponseEntity.ok("{\"sent\": true}");
    }
}