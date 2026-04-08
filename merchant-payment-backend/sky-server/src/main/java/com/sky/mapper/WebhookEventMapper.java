package com.sky.mapper;

import com.sky.entity.WebhookEvent;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface WebhookEventMapper {

    void insert(WebhookEvent webhookEvent);

    void update(WebhookEvent webhookEvent);

    WebhookEvent selectById(UUID id);

    List<WebhookEvent> selectByWebhookId(UUID webhookId);

    List<WebhookEvent> selectPendingEvents();
}