package com.sky.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Data
public class WebhookCreateDTO implements Serializable {

    @NotBlank(message = "URL is required")
    private String url;

    @NotEmpty(message = "At least one event type is required")
    private List<String> eventTypes;

    private Boolean isActive = true;
}