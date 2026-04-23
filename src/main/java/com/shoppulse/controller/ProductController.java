package com.shoppulse.controller;

import com.shoppulse.model.Product;
import com.shoppulse.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product performance analytics")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/top-sellers")
    @Operation(summary = "Get top selling products")
    public ResponseEntity<List<Map<String, Object>>> getTopSellers(
            Authentication auth,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(productService.getTopSellers((String) auth.getPrincipal(), limit));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get revenue by product category")
    public ResponseEntity<List<Map<String, Object>>> getCategories(Authentication auth) {
        return ResponseEntity.ok(productService.getCategoryBreakdown((String) auth.getPrincipal()));
    }

    @GetMapping("/{id}/analytics")
    @Operation(summary = "Get individual product analytics")
    public ResponseEntity<Product> getProductAnalytics(Authentication auth, @PathVariable String id) {
        return ResponseEntity.ok(productService.getProductAnalytics((String) auth.getPrincipal(), id));
    }
}
