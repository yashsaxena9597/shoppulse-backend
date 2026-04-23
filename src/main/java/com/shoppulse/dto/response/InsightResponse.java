package com.shoppulse.dto.response;

import com.shoppulse.model.Insight;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
public class InsightResponse {
    private String id;
    private String type;
    private String title;
    private String content;
    private String severity;
    private Map<String, Object> data;
    private boolean read;
    private Instant createdAt;

    public static InsightResponse from(Insight insight) {
        return InsightResponse.builder()
                .id(insight.getId())
                .type(insight.getType().name())
                .title(insight.getTitle())
                .content(insight.getContent())
                .severity(insight.getSeverity().name())
                .data(insight.getData())
                .read(insight.isRead())
                .createdAt(insight.getCreatedAt())
                .build();
    }
}
