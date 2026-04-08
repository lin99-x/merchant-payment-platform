package com.sky.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

@Data
public class WebhookQueryDTO implements Serializable {

    private int page = 1;

    private int pageSize = 10;

    private UUID merchantId;

    private String url;

    private Boolean isActive;
}