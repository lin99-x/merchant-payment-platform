package com.sky.service;

import com.sky.dto.WebhookCreateDTO;
import com.sky.dto.WebhookQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.WebhookEventVO;
import com.sky.vo.WebhookVO;

import java.util.UUID;

public interface WebhookService {

    WebhookVO createWebhook(WebhookCreateDTO dto);

    WebhookVO updateWebhook(UUID id, WebhookCreateDTO dto);

    void deleteWebhook(UUID id);

    WebhookVO getWebhookById(UUID id);

    PageResult listWebhooks(WebhookQueryDTO queryDTO);

    PageResult getWebhookEvents(UUID webhookId);

    void triggerWebhook(UUID merchantId, String eventType, Object payload);
}