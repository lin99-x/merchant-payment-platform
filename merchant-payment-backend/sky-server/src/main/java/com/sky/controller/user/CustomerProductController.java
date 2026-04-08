package com.sky.controller.user;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sky.entity.Product;
import com.sky.result.Result;
import com.sky.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/products")
@Slf4j
public class CustomerProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    @Operation(summary = "List active products for a merchant")
    public Result<List<Product>> getActiveProducts(@RequestParam UUID merchantId) {
        log.info("Getting active products for merchant: {}", merchantId);
        List<Product> products = productService.getActiveProductsByMerchantId(merchantId);
        return Result.success(products);
    }

}