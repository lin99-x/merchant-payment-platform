package com.sky.controller.user;

import com.sky.context.CustomerContext;
import com.sky.dto.PaymentMethodCreateDTO;
import com.sky.result.Result;
import com.sky.service.PaymentMethodService;
import com.sky.vo.PaymentMethodVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment-methods")
@Slf4j
public class CustomerPaymentMethodController {

    @Autowired
    private PaymentMethodService paymentMethodService;

    @GetMapping
    @Operation(summary = "List payment methods")
    public Result<List<PaymentMethodVO>> getPaymentMethods() {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        List<PaymentMethodVO> paymentMethods = paymentMethodService.getPaymentMethods(customerId);
        return Result.success(paymentMethods);
    }

    @PostMapping
    @Operation(summary = "Add payment method")
    public Result<PaymentMethodVO> addPaymentMethod(@Valid @RequestBody PaymentMethodCreateDTO dto) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        PaymentMethodVO paymentMethodVO = paymentMethodService.addPaymentMethod(customerId, dto);
        return Result.success(paymentMethodVO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get payment method")
    public Result<PaymentMethodVO> getPaymentMethod(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        PaymentMethodVO paymentMethodVO = paymentMethodService.getPaymentMethod(customerId, id);
        return Result.success(paymentMethodVO);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete payment method")
    public Result<String> deletePaymentMethod(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        paymentMethodService.deletePaymentMethod(customerId, id);
        return Result.success();
    }

    @PatchMapping("/{id}/default")
    @Operation(summary = "Set default payment method")
    public Result<PaymentMethodVO> setDefaultPaymentMethod(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        PaymentMethodVO paymentMethodVO = paymentMethodService.setDefaultPaymentMethod(customerId, id);
        return Result.success(paymentMethodVO);
    }
}