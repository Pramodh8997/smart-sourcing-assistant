package com.pramod.sourcing.controller;

import com.pramod.sourcing.model.Alert;
import com.pramod.sourcing.repository.AlertRepository;
import com.pramod.sourcing.service.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Scoring, recommendations (what-if via weights), trends and alerts. */
@RestController
@RequestMapping("/api")
public class InsightController {

    private final ScoringService scoring;
    private final TrendService trends;
    private final AlertService alertService;
    private final AlertRepository alerts;

    public InsightController(ScoringService scoring, TrendService trends,
                             AlertService alertService, AlertRepository alerts) {
        this.scoring = scoring; this.trends = trends; this.alertService = alertService; this.alerts = alerts;
    }

    /** Change the weights to run a what-if simulation. Example: ?price=0.7&delivery=0.2&quality=0.1 */
    @GetMapping("/products/{productId}/recommendations")
    public List<ScoringService.ScoredSupplier> recommend(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0.5") double price,
            @RequestParam(defaultValue = "0.3") double delivery,
            @RequestParam(defaultValue = "0.2") double quality,
            @RequestParam(defaultValue = "3") int top) {
        return scoring.rank(productId, price, delivery, quality, top);
    }

    @GetMapping("/products/{productId}/trend")
    public List<TrendService.TrendInfo> trend(@PathVariable Long productId) {
        return trends.analyze(productId);
    }

    @GetMapping("/alerts")
    public List<Alert> alerts() { return alerts.findAllByOrderByCreatedAtDesc(); }

    /** Run the daily checks on demand (handy for demos). */
    @PostMapping("/alerts/run")
    public Map<String, Integer> runNow() { return Map.of("newAlerts", alertService.runChecks()); }
}
