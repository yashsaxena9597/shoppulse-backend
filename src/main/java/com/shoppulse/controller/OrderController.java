package com.shoppulse.controller;

import com.shoppulse.dto.response.OrderResponse;
import com.shoppulse.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management and analytics")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    @Operation(summary = "Get paginated order list")
    public ResponseEntity<Page<OrderResponse>> getOrders(
            Authentication auth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String marketplace,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(orderService.getOrders(
                (String) auth.getPrincipal(), status, marketplace, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order detail")
    public ResponseEntity<OrderResponse> getOrder(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(orderService.getOrderById((String) auth.getPrincipal(), id));
    }

    @GetMapping("/revenue-breakdown")
    @Operation(summary = "Get revenue breakdown by marketplace and category")
    public ResponseEntity<Map<String, Object>> getRevenueBreakdown(
            Authentication auth,
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(orderService.getRevenueBreakdown((String) auth.getPrincipal(), days));
    }
}
