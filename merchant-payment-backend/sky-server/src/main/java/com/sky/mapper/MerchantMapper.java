package com.sky.mapper;

import com.sky.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;

import java.util.UUID;

@Mapper
public interface MerchantMapper {

    Merchant selectById(UUID id);

    Merchant selectByApiKey(String apiKey);
}