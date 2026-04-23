package com.shoppulse.scheduler;

import com.shoppulse.model.User;
import com.shoppulse.repository.UserRepository;
import com.shoppulse.service.InsightService;
import com.shoppulse.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class InsightScheduler {

    private final UserRepository userRepository;
    private final InsightService insightService;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * *") // Every day at 8 AM
    public void generateDailyInsights() {
        List<User> users = userRepository.findAll();
        log.info("Generating daily insights for {} users", users.size());

        for (User user : users) {
            try {
                var digest = insightService.getDailyDigest(user.getId());

                if (user.getNotificationPreferences().isDailySummary()) {
                    notificationService.sendPushNotification(
                            user.getId(),
                            "Daily Performance Summary",
                            digest.getContent().substring(0, Math.min(100, digest.getContent().length())),
                            Map.of("type", "DAILY_DIGEST", "insightId", digest.getId()));
                }
            } catch (Exception e) {
                log.error("Failed to generate daily insight for user: {}", user.getId(), e);
            }
        }
    }
}
