package com.shoppulse.controller;

import com.shoppulse.model.Product;
import com.shoppulse.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory and stock management")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    @Operation(summary = "Get all products with stock levels")
    public ResponseEntity<List<Product>> getInventory(Authentication auth) {
        return ResponseEntity.ok(inventoryService.getInventory((String) auth.getPrincipal()));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get low and critical stock alerts")
    public ResponseEntity<List<Product>> getAlerts(Authentication auth) {
        return ResponseEntity.ok(inventoryService.getAlerts((String) auth.getPrincipal()));
    }

    @PostMapping("/sync")
    @Operation(summary = "Trigger manual inventory sync")
    public ResponseEntity<Map<String, String>> triggerSync(Authentication auth) {
        // Will be implemented with SyncService in Phase 5
        return ResponseEntity.ok(Map.of("status", "sync_triggered", "message", "Inventory sync started"));
    }
}
