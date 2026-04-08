package com.sky.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sky.context.BaseContext;
import com.sky.dto.WebhookCreateDTO;
import com.sky.dto.WebhookQueryDTO;
import com.sky.entity.Merchant;
import com.sky.entity.Webhook;
import com.sky.entity.WebhookEvent;
import com.sky.enumeration.DeliveryStatus;
import com.sky.mapper.MerchantMapper;
import com.sky.mapper.WebhookEventMapper;
import com.sky.mapper.WebhookMapper;
import com.sky.result.PageResult;
import com.sky.service.WebhookService;
import com.sky.vo.WebhookEventVO;
import com.sky.vo.WebhookVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class WebhookServiceImpl implements WebhookService {

    private static final String HMAC_SHA256 = "HmacSHA256";

    @Autowired
    private WebhookMapper webhookMapper;

    @Autowired
    private WebhookEventMapper webhookEventMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public WebhookVO createWebhook(WebhookCreateDTO dto) {
        UUID merchantId = BaseContext.getCurrentMerchantId();

        Webhook webhook = Webhook.builder()
                .id(UUID.randomUUID())
                .merchantId(merchantId)
                .url(dto.getUrl())
                .eventTypes(dto.getEventTypes())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .build();

        webhookMapper.insert(webhook);
        return convertToVO(webhook);
    }

    @Override
    public WebhookVO updateWebhook(UUID id, WebhookCreateDTO dto) {
        Webhook webhook = webhookMapper.selectById(id);
        if (webhook == null) {
            throw new RuntimeException("Webhook not found");
        }

        if (!webhook.getMerchantId().equals(BaseContext.getCurrentMerchantId())) {
            throw new RuntimeException("Webhook not found");
        }

        webhook.setUrl(dto.getUrl());
        webhook.setEventTypes(dto.getEventTypes());
        webhook.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : webhook.getIsActive());

        webhookMapper.update(webhook);
        return convertToVO(webhook);
    }

    @Override
    public void deleteWebhook(UUID id) {
        Webhook webhook = webhookMapper.selectById(id);
        if (webhook == null) {
            throw new RuntimeException("Webhook not found");
        }

        if (!webhook.getMerchantId().equals(BaseContext.getCurrentMerchantId())) {
            throw new RuntimeException("Webhook not found");
        }

        webhook.setIsActive(false);
        webhookMapper.update(webhook);
    }

    @Override
    public WebhookVO getWebhookById(UUID id) {
        Webhook webhook = webhookMapper.selectById(id);
        if (webhook == null) {
            throw new RuntimeException("Webhook not found");
        }

        if (!webhook.getMerchantId().equals(BaseContext.getCurrentMerchantId())) {
            throw new RuntimeException("Webhook not found");
        }

        return convertToVO(webhook);
    }

    @Override
    public PageResult listWebhooks(WebhookQueryDTO queryDTO) {
        queryDTO.setMerchantId(BaseContext.getCurrentMerchantId());
        PageHelper.startPage(queryDTO.getPage(), queryDTO.getPageSize());

        List<Webhook> webhooks = webhookMapper.selectByQuery(queryDTO);
        PageInfo<Webhook> pageInfo = new PageInfo<>(webhooks);

        return new PageResult(pageInfo.getTotal(), pageInfo.getList().stream()
                .map(this::convertToVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Override
    public PageResult getWebhookEvents(UUID webhookId) {
        Webhook webhook = webhookMapper.selectById(webhookId);
        if (webhook == null || !webhook.getMerchantId().equals(BaseContext.getCurrentMerchantId())) {
            throw new RuntimeException("Webhook not found");
        }

        List<WebhookEvent> events = webhookEventMapper.selectByWebhookId(webhookId);
        return new PageResult((long) events.size(), events.stream()
                .map(this::convertEventToVO)
                .collect(java.util.stream.Collectors.toList()));
    }

    @Override
    public void triggerWebhook(UUID merchantId, String eventType, Object payload) {
        List<Webhook> webhooks = webhookMapper.selectByMerchantIdAndEventType(merchantId, eventType);

        for (Webhook webhook : webhooks) {
            try {
                Map<String, Object> payloadMap = new HashMap<>();
                payloadMap.put("event", eventType);
                payloadMap.put("data", payload);
                payloadMap.put("timestamp", OffsetDateTime.now().toString());

                String payloadJson = objectMapper.writeValueAsString(payloadMap);
                String signature = generateSignature(payloadJson, webhook.getMerchantId());

                WebhookEvent event = WebhookEvent.builder()
                        .id(UUID.randomUUID())
                        .webhookId(webhook.getId())
                        .eventType(eventType)
                        .payload(payloadMap)
                        .deliveryStatus(DeliveryStatus.PENDING)
                        .retryCount(0)
                        .build();

                webhookEventMapper.insert(event);

                deliverWebhookAsync(event.getId(), webhook.getUrl(), payloadJson, signature);

            } catch (Exception e) {
                log.error("Failed to trigger webhook: {}", e.getMessage());
            }
        }
    }

    @Async
    public void deliverWebhookAsync(UUID eventId, String url, String payload, String signature) {
        try {
            Thread.sleep(1000);

            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Signature", signature);
            headers.set("X-Webhook-Event-Id", eventId.toString());

            HttpEntity<String> request = new HttpEntity<>(payload, headers);

            try {
                restTemplate.postForEntity(url, request, String.class);

                WebhookEvent event = webhookEventMapper.selectById(eventId);
                event.setDeliveryStatus(DeliveryStatus.DELIVERED);
                event.setDeliveredAt(OffsetDateTime.now());
                webhookEventMapper.update(event);

                log.info("Webhook delivered successfully: eventId={}, url={}", eventId, url);

            } catch (Exception e) {
                handleDeliveryFailure(eventId, e.getMessage());
            }

        } catch (Exception e) {
            log.error("Webhook delivery failed: {}", e.getMessage());
            handleDeliveryFailure(eventId, e.getMessage());
        }
    }

    private void handleDeliveryFailure(UUID eventId, String errorMessage) {
        WebhookEvent event = webhookEventMapper.selectById(eventId);
        event.setDeliveryStatus(DeliveryStatus.FAILED);
        event.setRetryCount(event.getRetryCount() + 1);

        if (event.getRetryCount() < 3) {
            event.setNextRetryAt(OffsetDateTime.now().plusMinutes((long) Math.pow(2, event.getRetryCount())));
        }

        webhookEventMapper.update(event);
        log.error("Webhook delivery failed: eventId={}, error={}", eventId, errorMessage);
    }

    private String generateSignature(String payload, UUID merchantId) {
        try {
            Merchant merchant = merchantMapper.selectById(merchantId);
            if (merchant == null || merchant.getWebhookSecret() == null) {
                log.warn("Merchant or webhook secret not found, returning empty signature");
                return "";
            }

            String secret = merchant.getWebhookSecret();
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKeySpec);
            byte[] hmacBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hmacBytes);

        } catch (Exception e) {
            log.error("Failed to generate signature: {}", e.getMessage());
            return "";
        }
    }

    private WebhookVO convertToVO(Webhook webhook) {
        return WebhookVO.builder()
                .id(webhook.getId())
                .merchantId(webhook.getMerchantId())
                .url(webhook.getUrl())
                .eventTypes(webhook.getEventTypes())
                .isActive(webhook.getIsActive())
                .createdAt(webhook.getCreatedAt())
                .updatedAt(webhook.getUpdatedAt())
                .build();
    }

    private WebhookEventVO convertEventToVO(WebhookEvent event) {
        return WebhookEventVO.builder()
                .id(event.getId())
                .webhookId(event.getWebhookId())
                .eventType(event.getEventType())
                .payload(event.getPayload())
                .deliveryStatus(event.getDeliveryStatus())
                .retryCount(event.getRetryCount())
                .nextRetryAt(event.getNextRetryAt())
                .deliveredAt(event.getDeliveredAt())
                .createdAt(event.getCreatedAt())
                .build();
    }
}