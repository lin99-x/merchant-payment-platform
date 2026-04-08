package com.sky.mapper;

import com.sky.dto.WebhookQueryDTO;
import com.sky.entity.Webhook;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface WebhookMapper {

    void insert(Webhook webhook);

    void update(Webhook webhook);

    Webhook selectById(UUID id);

    List<Webhook> selectByQuery(WebhookQueryDTO queryDTO);

    List<Webhook> selectByMerchantIdAndEventType(UUID merchantId, String eventType);
}