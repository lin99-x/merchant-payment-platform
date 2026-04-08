package com.sky.service;

import com.sky.dto.PaymentMethodCreateDTO;
import com.sky.vo.PaymentMethodVO;

import java.util.List;
import java.util.UUID;

public interface PaymentMethodService {

    PaymentMethodVO addPaymentMethod(UUID customerId, PaymentMethodCreateDTO dto);

    List<PaymentMethodVO> getPaymentMethods(UUID customerId);

    PaymentMethodVO getPaymentMethod(UUID customerId, UUID paymentMethodId);

    void deletePaymentMethod(UUID customerId, UUID paymentMethodId);

    PaymentMethodVO setDefaultPaymentMethod(UUID customerId, UUID paymentMethodId);
}