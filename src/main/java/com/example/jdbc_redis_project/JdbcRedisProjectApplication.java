package com.example.jdbc_redis_project;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootApplication
public class JdbcRedisProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(JdbcRedisProjectApplication.class, args);
	}

	@Bean
    CommandLineRunner testDatabaseConnection(JdbcTemplate jdbcTemplate) {

        return args -> {

            Integer result = jdbcTemplate.queryForObject(
                "SELECT 1",
                Integer.class
            );

            System.out.println("================================");
            System.out.println("MySQL Connection Successful!");
            System.out.println("Database Test Result: " + result);
            System.out.println("================================");
        };

	}

}
