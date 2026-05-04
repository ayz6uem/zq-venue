package com.community.common.dto;

import com.community.common.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebSocketMessage<T> implements Serializable {

    private String messageId;
    private NotificationType type;
    private T data;
    private Map<String, Object> extra;
    private LocalDateTime timestamp;

    public static <T> WebSocketMessage<T> of(NotificationType type, T data) {
        return WebSocketMessage.<T>builder()
                .messageId(generateMessageId())
                .type(type)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> WebSocketMessage<T> of(NotificationType type, T data, Map<String, Object> extra) {
        return WebSocketMessage.<T>builder()
                .messageId(generateMessageId())
                .type(type)
                .data(data)
                .extra(extra)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private static String generateMessageId() {
        return "WS-" + System.currentTimeMillis() + "-" + (int) (Math.random() * 10000);
    }
}
