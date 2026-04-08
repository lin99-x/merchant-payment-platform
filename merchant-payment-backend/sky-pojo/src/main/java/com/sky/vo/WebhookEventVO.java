package com.sky.vo;

import com.sky.enumeration.DeliveryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WebhookEventVO implements Serializable {

    private UUID id;

    private UUID webhookId;

    private String eventType;

    private Map<String, Object> payload;

    private DeliveryStatus deliveryStatus;

    private Integer retryCount;

    private OffsetDateTime nextRetryAt;

    private OffsetDateTime deliveredAt;

    private OffsetDateTime createdAt;
}