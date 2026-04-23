package com.shoppulse.controller;

import com.shoppulse.model.User;
import com.shoppulse.repository.UserRepository;
import com.shoppulse.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Push notification preferences and FCM token management")
public class NotificationController {

    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @GetMapping("/preferences")
    @Operation(summary = "Get notification preferences")
    public ResponseEntity<User.NotificationPreferences> getPreferences(Authentication auth) {
        User user = userRepository.findById((String) auth.getPrincipal()).orElseThrow();
        return ResponseEntity.ok(user.getNotificationPreferences());
    }

    @PutMapping("/preferences")
    @Operation(summary = "Update notification preferences")
    public ResponseEntity<User.NotificationPreferences> updatePreferences(
            Authentication auth,
            @RequestBody User.NotificationPreferences preferences) {
        User user = userRepository.findById((String) auth.getPrincipal()).orElseThrow();
        user.setNotificationPreferences(preferences);
        userRepository.save(user);
        return ResponseEntity.ok(preferences);
    }

    @PostMapping("/fcm-token")
    @Operation(summary = "Register device FCM token")
    public ResponseEntity<Map<String, String>> registerToken(
            Authentication auth,
            @RequestBody Map<String, String> body) {
        notificationService.registerFcmToken((String) auth.getPrincipal(), body.get("token"));
        return ResponseEntity.ok(Map.of("status", "registered"));
    }
}
