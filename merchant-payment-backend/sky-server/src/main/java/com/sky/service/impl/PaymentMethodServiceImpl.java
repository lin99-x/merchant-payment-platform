package com.sky.service.impl;

import com.sky.dto.PaymentMethodCreateDTO;
import com.sky.entity.PaymentMethod;
import com.sky.mapper.PaymentMethodMapper;
import com.sky.service.PaymentMethodService;
import com.sky.vo.PaymentMethodVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PaymentMethodServiceImpl implements PaymentMethodService {

    @Autowired
    private PaymentMethodMapper paymentMethodMapper;

    @Override
    public PaymentMethodVO addPaymentMethod(UUID customerId, PaymentMethodCreateDTO dto) {
        // Check if this is the first payment method - make it default
        List<PaymentMethod> existingMethods = paymentMethodMapper.selectByCustomerId(customerId);
        boolean isFirstMethod = existingMethods.isEmpty();
        
        // If user wants to set as default, unset other defaults first
        if (dto.getIsDefault() != null && dto.getIsDefault()) {
            for (PaymentMethod method : existingMethods) {
                method.setIsDefault(false);
                paymentMethodMapper.update(method);
            }
            isFirstMethod = true;
        }

        PaymentMethod paymentMethod = PaymentMethod.builder()
                .customerId(customerId)
                .type(dto.getType())
                .provider(dto.getProvider())
                .token(dto.getToken())
                .last4(dto.getLast4())
                .expiryMonth(dto.getExpiryMonth())
                .expiryYear(dto.getExpiryYear())
                .isDefault(isFirstMethod || (dto.getIsDefault() != null && dto.getIsDefault()))
                .build();

        paymentMethodMapper.insert(paymentMethod);

        log.info("Payment method added for customer: {}", customerId);
        return convertToVO(paymentMethod);
    }

    @Override
    public List<PaymentMethodVO> getPaymentMethods(UUID customerId) {
        List<PaymentMethod> paymentMethods = paymentMethodMapper.selectByCustomerId(customerId);
        return paymentMethods.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentMethodVO getPaymentMethod(UUID customerId, UUID paymentMethodId) {
        PaymentMethod paymentMethod = paymentMethodMapper.selectById(paymentMethodId);
        
        if (paymentMethod == null || !paymentMethod.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Payment method not found");
        }
        
        return convertToVO(paymentMethod);
    }

    @Override
    public void deletePaymentMethod(UUID customerId, UUID paymentMethodId) {
        PaymentMethod paymentMethod = paymentMethodMapper.selectById(paymentMethodId);
        
        if (paymentMethod == null || !paymentMethod.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Payment method not found");
        }
        
        paymentMethodMapper.delete(paymentMethodId);
        log.info("Payment method deleted: {}", paymentMethodId);
    }

    @Override
    public PaymentMethodVO setDefaultPaymentMethod(UUID customerId, UUID paymentMethodId) {
        PaymentMethod paymentMethod = paymentMethodMapper.selectById(paymentMethodId);
        
        if (paymentMethod == null || !paymentMethod.getCustomerId().equals(customerId)) {
            throw new RuntimeException("Payment method not found");
        }

        // Unset all other defaults
        List<PaymentMethod> existingMethods = paymentMethodMapper.selectByCustomerId(customerId);
        for (PaymentMethod method : existingMethods) {
            if (method.getIsDefault()) {
                method.setIsDefault(false);
                paymentMethodMapper.update(method);
            }
        }

        // Set this as default
        paymentMethod.setIsDefault(true);
        paymentMethodMapper.update(paymentMethod);

        log.info("Default payment method set: {}", paymentMethodId);
        return convertToVO(paymentMethod);
    }

    private PaymentMethodVO convertToVO(PaymentMethod paymentMethod) {
        return PaymentMethodVO.builder()
                .id(paymentMethod.getId())
                .customerId(paymentMethod.getCustomerId())
                .type(paymentMethod.getType())
                .provider(paymentMethod.getProvider())
                .last4(paymentMethod.getLast4())
                .expiryMonth(paymentMethod.getExpiryMonth())
                .expiryYear(paymentMethod.getExpiryYear())
                .isDefault(paymentMethod.getIsDefault())
                .createdAt(paymentMethod.getCreatedAt())
                .build();
    }
}