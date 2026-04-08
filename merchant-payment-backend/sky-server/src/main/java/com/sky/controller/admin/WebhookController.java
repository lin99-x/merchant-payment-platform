package com.sky.controller.admin;

import com.sky.dto.WebhookCreateDTO;
import com.sky.dto.WebhookQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.WebhookService;
import com.sky.vo.WebhookVO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/admin/webhooks")
@Slf4j
public class WebhookController {

    @Autowired
    private WebhookService webhookService;

    @PostMapping
    @Operation(summary = "Create a new webhook")
    public Result<WebhookVO> createWebhook(@Valid @RequestBody WebhookCreateDTO dto) {
        log.info("Creating webhook: {}", dto);
        WebhookVO webhookVO = webhookService.createWebhook(dto);
        return Result.success(webhookVO);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a webhook")
    public Result<WebhookVO> updateWebhook(@PathVariable UUID id, @Valid @RequestBody WebhookCreateDTO dto) {
        log.info("Updating webhook: {}, {}", id, dto);
        WebhookVO webhookVO = webhookService.updateWebhook(id, dto);
        return Result.success(webhookVO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a webhook")
    public Result<String> deleteWebhook(@PathVariable UUID id) {
        log.info("Deleting webhook: {}", id);
        webhookService.deleteWebhook(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get webhook by ID")
    public Result<WebhookVO> getWebhook(@PathVariable UUID id) {
        log.info("Getting webhook: {}", id);
        WebhookVO webhookVO = webhookService.getWebhookById(id);
        return Result.success(webhookVO);
    }

    @GetMapping
    @Operation(summary = "List webhooks")
    public Result<PageResult> listWebhooks(@Valid WebhookQueryDTO queryDTO) {
        log.info("Listing webhooks: {}", queryDTO);
        PageResult pageResult = webhookService.listWebhooks(queryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}/events")
    @Operation(summary = "Get webhook events")
    public Result<PageResult> getWebhookEvents(@PathVariable UUID id) {
        log.info("Getting webhook events: {}", id);
        PageResult pageResult = webhookService.getWebhookEvents(id);
        return Result.success(pageResult);
    }
}