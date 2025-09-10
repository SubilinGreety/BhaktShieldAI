
package com.example.BhaktshieldAI;

import org.springframework.web.bind.annotation.*;
        import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = "*") // allow React frontend to call API
public class AlertController {

    private final AlertRepository alertRepo;

    public AlertController(AlertRepository alertRepo) {
        this.alertRepo = alertRepo;
    }

    // ✅ Add new alert (called by AI script)
    @PostMapping
    public Alert createAlert(@RequestBody Alert alert) {
        return alertRepo.save(alert);
    }

    // ✅ Get all alerts
    @GetMapping
    public List<Alert> getAllAlerts() {
        return alertRepo.findAll();
    }

    // ✅ Get recent alerts (last 20 sorted by timestamp)
    @GetMapping("/recent")
    public List<Alert> getRecentAlerts() {
        return alertRepo.findAll()
                .stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(20)
                .toList();
    }

    // ✅ Get alerts filtered by type
    @GetMapping("/byType")
    public List<Alert> getAlertsByType(@RequestParam String type) {
        return alertRepo.findAll()
                .stream()
                .filter(a -> a.getType().equalsIgnoreCase(type))
                .toList();
    }
    @GetMapping("/stats")
    public AlertStats getStats() {
        var alerts = alertRepo.findAll();
        var now = java.time.LocalDateTime.now();

        long total = alerts.size();
        long crowd = alerts.stream().filter(a -> a.getType().equalsIgnoreCase("CROWD_SURGE")).count();
        long suspicious = alerts.stream().filter(a -> a.getType().equalsIgnoreCase("SUSPICIOUS_BEHAVIOR")).count();
        long missing = alerts.stream().filter(a -> a.getType().equalsIgnoreCase("MISSING_FOUND")).count();

        long lastHour = alerts.stream().filter(a -> a.getTimestamp().isAfter(now.minusHours(1))).count();
        long last24h = alerts.stream().filter(a -> a.getTimestamp().isAfter(now.minusHours(24))).count();

        return new AlertStats(total, crowd, suspicious, missing, lastHour, last24h);
    }

    @GetMapping("/graphData")
    public Map<String, Map<String, Long>> getGraphData() {
        var alerts = alertRepo.findAll();

        // Group by date and type
        Map<String, Map<String, Long>> groupedData = alerts.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getTimestamp().toLocalDate().toString(), // group by date
                        Collectors.groupingBy(
                                Alert::getType,
                                Collectors.counting()
                        )
                ));

        // Ensure all types exist for each date (to avoid nulls in chart)
        for (var date : groupedData.keySet()) {
            Map<String, Long> typeCounts = groupedData.get(date);
            typeCounts.putIfAbsent("CROWD_SURGE", 0L);
            typeCounts.putIfAbsent("SUSPICIOUS_BEHAVIOR", 0L);
            typeCounts.putIfAbsent("MISSING_FOUND", 0L);
        }

        return new TreeMap<>(groupedData); // sorted by date
    }



}
