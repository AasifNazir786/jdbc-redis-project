package com.example.jdbc_redis_project.service;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisService {

    private final StringRedisTemplate redisTemplate;

    // Constructor injection.
    public RedisService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    // Store a key-value pair with an expiration time.
    public void save(String key, String value) {

        redisTemplate.opsForValue().set(
                key,
                value,
                Duration.ofMinutes(10)
        );
    }

    // Retrieve a value using its key.
    public String get(String key) {

        return redisTemplate.opsForValue().get(key);
    }

    // Delete a key from Redis.
    public void delete(String key) {

        redisTemplate.delete(key);
    }

    // Check whether a key exists.
    public boolean exists(String key) {

        return Boolean.TRUE.equals(
                redisTemplate.hasKey(key)
        );
    }
}
