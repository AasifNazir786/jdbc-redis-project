package com.example.jdbc_redis_project.controller;

import com.example.jdbc_redis_project.service.RedisService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis")
public class RedisTestController {

    private final RedisService redisService;

    public RedisTestController(RedisService redisService) {
        this.redisService = redisService;
    }

    // Store a value in Redis.
    @PostMapping("/{key}")
    public String save(
            @PathVariable String key,
            @RequestBody String value) {

        redisService.save(key, value);

        return "Value saved in Redis";
    }

    // Retrieve a value from Redis.
    @GetMapping("/{key}")
    public String get(@PathVariable String key) {

        String value = redisService.get(key);

        return value != null ? value : "Key not found";
    }

    // Delete a Redis key.
    @DeleteMapping("/{key}")
    public String delete(@PathVariable String key) {

        redisService.delete(key);

        return "Key deleted";
    }
}
