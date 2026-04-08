package com.sky.service.impl;

import com.sky.dto.CustomerRegisterDTO;
import com.sky.entity.Customer;
import com.sky.mapper.CustomerMapper;
import com.sky.service.CustomerService;
import com.sky.vo.CustomerVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@Slf4j
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public CustomerVO register(CustomerRegisterDTO dto) {
        // Check if email already exists for this merchant
        Customer existingCustomer = customerMapper.selectByEmailAndMerchantId(dto.getEmail(), dto.getMerchantId());
        if (existingCustomer != null) {
            throw new RuntimeException("Customer with this email already exists for this merchant");
        }

        // Generate API key (like Stripe)
        String apiKey = "sk_" + UUID.randomUUID().toString().replace("-", "");

        // Create customer
        Customer customer = Customer.builder()
                .id(UUID.randomUUID())
                .merchantId(dto.getMerchantId())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .name(dto.getName())
                .password(passwordEncoder.encode(dto.getPassword()))
                .apiKey(apiKey)
                .build();

        customerMapper.insert(customer);

        log.info("Customer registered: {}", customer.getId());
        return convertToVO(customer);
    }

    @Override
    public CustomerVO loginByPassword(String email, String password, UUID merchantId) {
        Customer customer = customerMapper.selectByEmailAndMerchantId(email, merchantId);
        if (customer == null) {
            throw new RuntimeException("Invalid email or password");
        }
        
        if (customer.getPassword() == null || !passwordEncoder.matches(password, customer.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        log.info("Customer logged in with password: {}", customer.getId());
        return convertToVO(customer);
    }

    @Override
    public CustomerVO loginByApiKey(String apiKey) {
        Customer customer = customerMapper.selectByApiKey(apiKey);
        if (customer == null) {
            throw new RuntimeException("Invalid API key");
        }

        log.info("Customer logged in: {}", customer.getId());
        return convertToVO(customer);
    }

    @Override
    public CustomerVO getCurrentCustomer(UUID customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }
        return convertToVO(customer);
    }

    @Override
    public CustomerVO updateCustomer(UUID customerId, CustomerRegisterDTO dto) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        if (dto.getEmail() != null) {
            customer.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            customer.setPhone(dto.getPhone());
        }
        if (dto.getName() != null) {
            customer.setName(dto.getName());
        }

        customerMapper.update(customer);
        return convertToVO(customer);
    }

    @Override
    public void regenerateApiKey(UUID customerId) {
        Customer customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        String newApiKey = "sk_" + UUID.randomUUID().toString().replace("-", "");
        customer.setApiKey(newApiKey);
        customerMapper.update(customer);

        log.info("API key regenerated for customer: {}", customerId);
    }

    private CustomerVO convertToVO(Customer customer) {
        return CustomerVO.builder()
                .id(customer.getId())
                .merchantId(customer.getMerchantId())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .name(customer.getName())
                .apiKey(customer.getApiKey())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }
}