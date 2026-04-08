package com.sky.mapper;

import com.sky.entity.PaymentMethod;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface PaymentMethodMapper {

    void insert(PaymentMethod paymentMethod);

    void update(PaymentMethod paymentMethod);

    void delete(UUID id);

    PaymentMethod selectById(UUID id);

    List<PaymentMethod> selectByCustomerId(UUID customerId);

    PaymentMethod selectDefaultByCustomerId(UUID customerId);
}