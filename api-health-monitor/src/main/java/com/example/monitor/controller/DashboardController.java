package com.example.monitor.controller;

import com.example.monitor.model.ApiHealthLog;
import com.example.monitor.model.MonitoredApi;
import com.example.monitor.repository.ApiHealthLogRepository;
import com.example.monitor.repository.MonitoredApiRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired private MonitoredApiRepository apiRepository;
    @Autowired private ApiHealthLogRepository logRepository;

    @GetMapping("/")
    public String dashboard(Model model) {
        // Simple force-reset logic
        if (apiRepository.count() != 4) {
            reset();
        }
        model.addAttribute("apis", apiRepository.findAll());
        return "dashboard";
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats() {
        Map<String, Object> data = new HashMap<>();
        apiRepository.findAll().forEach(api -> {
            data.put("api_" + api.getId(), logRepository.findTop50ByApiIdOrderByTimestampDesc(api.getId()));
        });
        return data;
    }

    private void reset() {
        logRepository.deleteAll();
        apiRepository.deleteAll();
        apiRepository.saveAll(Arrays.asList(
                create("Payment Service", "http://127.0.0.1:8080/mock/payment"),
                create("Inventory Manager", "http://127.0.0.1:8080/mock/inventory"),
                create("Legacy CRM", "http://127.0.0.1:8080/mock/legacy"),
                create("Notification Engine", "http://127.0.0.1:8080/mock/notifications")
        ));
    }

    private MonitoredApi create(String n, String u) {
        MonitoredApi a = new MonitoredApi();
        a.setName(n); a.setUrl(u); a.setMethod("GET");
        return a;
    }
}