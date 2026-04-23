package com.shoppulse.controller;

import com.shoppulse.exception.AppException;
import com.shoppulse.model.Marketplace;
import com.shoppulse.repository.MarketplaceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/marketplaces")
@RequiredArgsConstructor
@Tag(name = "Marketplaces", description = "Marketplace connection management")
public class MarketplaceController {

    private final MarketplaceRepository marketplaceRepository;

    @GetMapping
    @Operation(summary = "List connected marketplaces")
    public ResponseEntity<List<Marketplace>> list(Authentication auth) {
        return ResponseEntity.ok(marketplaceRepository.findByUserId((String) auth.getPrincipal()));
    }

    @PostMapping("/shopify/connect")
    @Operation(summary = "Connect Shopify store")
    public ResponseEntity<Marketplace> connectShopify(
            Authentication auth,
            @RequestBody Map<String, String> body) {
        Marketplace marketplace = Marketplace.builder()
                .userId((String) auth.getPrincipal())
                .type(Marketplace.MarketplaceType.SHOPIFY)
                .name(body.get("shopDomain"))
                .credentials(Map.of(
                        "shopDomain", body.get("shopDomain"),
                        "accessToken", body.get("accessToken")))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(marketplaceRepository.save(marketplace));
    }

    @PostMapping("/amazon/connect")
    @Operation(summary = "Connect Amazon SP-API")
    public ResponseEntity<Marketplace> connectAmazon(
            Authentication auth,
            @RequestBody Map<String, String> body) {
        Marketplace marketplace = Marketplace.builder()
                .userId((String) auth.getPrincipal())
                .type(Marketplace.MarketplaceType.AMAZON)
                .name("Amazon - " + body.getOrDefault("marketplaceId", "US"))
                .credentials(Map.of(
                        "refreshToken", body.get("refreshToken"),
                        "marketplaceId", body.getOrDefault("marketplaceId", "ATVPDKIKX0DER")))
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(marketplaceRepository.save(marketplace));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Disconnect marketplace")
    public ResponseEntity<Void> disconnect(Authentication auth, @PathVariable String id) {
        Marketplace marketplace = marketplaceRepository.findById(id)
                .filter(m -> m.getUserId().equals(auth.getPrincipal()))
                .orElseThrow(() -> AppException.notFound("Marketplace not found"));
        marketplaceRepository.delete(marketplace);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get marketplace sync status")
    public ResponseEntity<Map<String, Object>> getStatus(Authentication auth, @PathVariable String id) {
        Marketplace marketplace = marketplaceRepository.findById(id)
                .filter(m -> m.getUserId().equals(auth.getPrincipal()))
                .orElseThrow(() -> AppException.notFound("Marketplace not found"));
        return ResponseEntity.ok(Map.of(
                "syncStatus", marketplace.getSyncStatus(),
                "lastSyncAt", marketplace.getLastSyncAt() != null ? marketplace.getLastSyncAt().toString() : "never"));
    }
}
