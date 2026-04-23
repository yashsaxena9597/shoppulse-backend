package com.shoppulse.controller;

import com.shoppulse.dto.response.DashboardSummaryResponse;
import com.shoppulse.dto.response.RevenueTimeSeriesResponse;
import com.shoppulse.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard KPIs and analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get today's KPIs")
    public ResponseEntity<DashboardSummaryResponse> getSummary(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getSummary((String) auth.getPrincipal()));
    }

    @GetMapping("/revenue")
    @Operation(summary = "Get revenue time series")
    public ResponseEntity<RevenueTimeSeriesResponse> getRevenue(
            Authentication auth,
            @RequestParam(defaultValue = "daily") String period) {
        return ResponseEntity.ok(dashboardService.getRevenueTimeSeries((String) auth.getPrincipal(), period));
    }

    @GetMapping("/orders-by-status")
    @Operation(summary = "Get orders grouped by status")
    public ResponseEntity<Map<String, Long>> getOrdersByStatus(Authentication auth) {
        return ResponseEntity.ok(dashboardService.getOrdersByStatus((String) auth.getPrincipal()));
    }
}
