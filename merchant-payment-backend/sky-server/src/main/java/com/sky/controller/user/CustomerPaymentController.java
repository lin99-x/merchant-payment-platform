package com.sky.controller.user;

import com.sky.context.CustomerContext;
import com.sky.entity.Payment;
import com.sky.result.Result;
import com.sky.service.PaymentService;
import com.sky.vo.PaymentStatusVO;
import com.sky.vo.PaymentVO;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class CustomerPaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/{id}")
    @Operation(summary = "Get payment details")
    public Result<PaymentVO> getMyPayment(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        Payment payment = paymentService.getPaymentById(id);
        
        if (payment == null || !payment.getCustomerId().equals(customerId)) {
            return Result.error("Payment not found");
        }
        
        PaymentVO paymentVO = PaymentVO.builder()
                .id(payment.getId())
                .merchantId(payment.getMerchantId())
                .customerId(payment.getCustomerId())
                .paymentMethodId(payment.getPaymentMethodId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .description(payment.getDescription())
                .paidAt(payment.getPaidAt())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
        
        return Result.success(paymentVO);
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get payment status")
    public Result<PaymentStatusVO> getMyPaymentStatus(@PathVariable UUID id) {
        UUID customerId = CustomerContext.getCurrentCustomerId();
        PaymentStatusVO paymentStatusVO = paymentService.getPaymentStatus(id);
        
        // Verify the payment belongs to this customer
        if (paymentStatusVO == null || !paymentStatusVO.getCustomerId().equals(customerId)) {
            return Result.error("Payment not found");
        }
        
        return Result.success(paymentStatusVO);
    }
}