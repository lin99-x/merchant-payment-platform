package com.sky.mapper;

import com.sky.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface TransactionMapper {

    void insert(Transaction transaction);

    void update(Transaction transaction);

    Transaction selectById(UUID id);

    List<Transaction> selectByPaymentId(UUID paymentId);
}