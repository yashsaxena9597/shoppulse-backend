package com.shoppulse.service;

import com.shoppulse.ai.AnomalyDetector;
import com.shoppulse.ai.DigestGenerator;
import com.shoppulse.ai.SalesForecaster;
import com.shoppulse.dto.response.InsightResponse;
import com.shoppulse.model.Insight;
import com.shoppulse.repository.InsightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InsightService {

    private final InsightRepository insightRepository;
    private final DigestGenerator digestGenerator;
    private final AnomalyDetector anomalyDetector;
    private final SalesForecaster salesForecaster;

    public InsightResponse getDailyDigest(String userId) {
        String digest = digestGenerator.generateDailyDigest(userId);
        Insight insight = Insight.builder()
                .userId(userId)
                .type(Insight.InsightType.DAILY_DIGEST)
                .title("Daily Performance Summary")
                .content(digest)
                .severity(Insight.Severity.INFO)
                .build();
        insight = insightRepository.save(insight);
        return InsightResponse.from(insight);
    }

    public InsightResponse getAnomalies(String userId) {
        String analysis = anomalyDetector.detectAnomalies(userId);
        Insight insight = Insight.builder()
                .userId(userId)
                .type(Insight.InsightType.ANOMALY)
                .title("Anomaly Detection Report")
                .content(analysis)
                .severity(analysis.toLowerCase().contains("anomal") ? Insight.Severity.WARNING : Insight.Severity.INFO)
                .build();
        insight = insightRepository.save(insight);
        return InsightResponse.from(insight);
    }

    public InsightResponse getForecast(String userId, int days) {
        String forecast = salesForecaster.forecast(userId, days);
        Insight insight = Insight.builder()
                .userId(userId)
                .type(Insight.InsightType.FORECAST)
                .title(days + "-Day Sales Forecast")
                .content(forecast)
                .severity(Insight.Severity.INFO)
                .build();
        insight = insightRepository.save(insight);
        return InsightResponse.from(insight);
    }

    public List<InsightResponse> getRecentInsights(String userId) {
        return insightRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(InsightResponse::from)
                .toList();
    }
}
