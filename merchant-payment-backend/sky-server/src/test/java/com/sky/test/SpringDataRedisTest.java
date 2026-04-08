package com.sky.test;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.ZSetOperations;

// @SpringBootTest
public class SpringDataRedisTest {

    @Autowired
    private RedisTemplate redisTemplate;

    @Test
    public void testRedisTemplate() {
        System.out.println(redisTemplate);
        ValueOperations opsForValue = redisTemplate.opsForValue();
        HashOperations opsForHash = redisTemplate.opsForHash();
        ListOperations opsForList = redisTemplate.opsForList();
        SetOperations opsForSet = redisTemplate.opsForSet();
        ZSetOperations opsForZSet = redisTemplate.opsForZSet();
    }

    @Test
    public void testStringRedisTemplate() {
        // Set a string value
        redisTemplate.opsForValue().set("city", "Uppsala");
        // Get the string value
        String city = (String) redisTemplate.opsForValue().get("city");
        System.out.println("City: " + city);
    }

}
