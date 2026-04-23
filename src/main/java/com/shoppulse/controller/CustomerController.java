package com.shoppulse.controller;

import com.shoppulse.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer analytics")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/overview")
    @Operation(summary = "Get customer overview (new vs returning)")
    public ResponseEntity<Map<String, Object>> getOverview(Authentication auth) {
        return ResponseEntity.ok(customerService.getOverview((String) auth.getPrincipal()));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top customers by spend")
    public ResponseEntity<List<Map<String, Object>>> getTopCustomers(
            Authentication auth,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(customerService.getTopCustomers((String) auth.getPrincipal(), limit));
    }

    @GetMapping("/geo")
    @Operation(summary = "Get geographic distribution of orders")
    public ResponseEntity<List<Map<String, Object>>> getGeoDistribution(Authentication auth) {
        return ResponseEntity.ok(customerService.getGeoDistribution((String) auth.getPrincipal()));
    }
}
