package com.shoppulse.service;

import com.shoppulse.model.User;
import com.shoppulse.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserRepository userRepository;

    public void sendPushNotification(String userId, String title, String body, Map<String, String> data) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || user.getFcmTokens().isEmpty()) {
            log.debug("No FCM tokens for user: {}", userId);
            return;
        }

        for (String token : user.getFcmTokens()) {
            sendToFCM(token, title, body, data);
        }
    }

    public void registerFcmToken(String userId, String token) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        if (!user.getFcmTokens().contains(token)) {
            user.getFcmTokens().add(token);
            userRepository.save(user);
            log.info("Registered FCM token for user: {}", userId);
        }
    }

    private void sendToFCM(String token, String title, String body, Map<String, String> data) {
        // Firebase FCM HTTP v1 API integration
        // In production, use Firebase Admin SDK
        log.info("Sending push notification to token: {}... | Title: {}", token.substring(0, 10), title);
        // TODO: Implement actual FCM sending with Firebase Admin SDK
    }
}
