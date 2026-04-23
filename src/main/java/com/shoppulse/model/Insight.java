package com.shoppulse.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "insights")
public class Insight {
    @Id
    private String id;

    @Indexed
    private String userId;

    private InsightType type;
    private String title;
    private String content;
    private Severity severity;
    private Map<String, Object> data;

    @Builder.Default
    private boolean read = false;

    @CreatedDate
    private Instant createdAt;

    public enum InsightType {
        DAILY_DIGEST, ANOMALY, FORECAST, RECOMMENDATION
    }

    public enum Severity {
        INFO, WARNING, CRITICAL
    }
}
