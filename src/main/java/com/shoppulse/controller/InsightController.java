package com.shoppulse.controller;

import com.shoppulse.dto.response.InsightResponse;
import com.shoppulse.service.InsightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/insights")
@RequiredArgsConstructor
@Tag(name = "AI Insights", description = "AI-powered analytics and forecasting")
public class InsightController {

    private final InsightService insightService;

    @GetMapping("/daily-digest")
    @Operation(summary = "Get AI-generated daily performance summary")
    public ResponseEntity<InsightResponse> getDailyDigest(Authentication auth) {
        return ResponseEntity.ok(insightService.getDailyDigest((String) auth.getPrincipal()));
    }

    @GetMapping("/anomalies")
    @Operation(summary = "Detect anomalies in recent data")
    public ResponseEntity<InsightResponse> getAnomalies(Authentication auth) {
        return ResponseEntity.ok(insightService.getAnomalies((String) auth.getPrincipal()));
    }

    @GetMapping("/forecast")
    @Operation(summary = "Get sales forecast")
    public ResponseEntity<InsightResponse> getForecast(
            Authentication auth,
            @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(insightService.getForecast((String) auth.getPrincipal(), days));
    }

    @GetMapping
    @Operation(summary = "Get recent insights")
    public ResponseEntity<List<InsightResponse>> getRecent(Authentication auth) {
        return ResponseEntity.ok(insightService.getRecentInsights((String) auth.getPrincipal()));
    }
}
