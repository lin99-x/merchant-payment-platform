package com.sky.service;

import com.sky.dto.CustomerRegisterDTO;
import com.sky.vo.CustomerVO;

import java.util.UUID;

public interface CustomerService {

    CustomerVO register(CustomerRegisterDTO dto);

    CustomerVO loginByApiKey(String apiKey);

    CustomerVO loginByPassword(String email, String password, UUID merchantId);

    CustomerVO getCurrentCustomer(UUID customerId);

    CustomerVO updateCustomer(UUID customerId, CustomerRegisterDTO dto);

    void regenerateApiKey(UUID customerId);
}