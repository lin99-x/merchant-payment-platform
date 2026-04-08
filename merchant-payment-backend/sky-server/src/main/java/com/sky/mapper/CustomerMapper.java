package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.entity.Customer;
import com.sky.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;

import java.util.UUID;

@Mapper
public interface CustomerMapper {

    @AutoFill(value = OperationType.INSERT)
    void insert(Customer customer);

    @AutoFill(value = OperationType.UPDATE)
    void update(Customer customer);

    Customer selectById(UUID id);

    Customer selectByEmail(String email);

    Customer selectByEmailAndMerchantId(String email, UUID merchantId);

    Customer selectByApiKey(String apiKey);
}