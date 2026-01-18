package com.tcs.snake;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.tcs.snake.mapper")
public class SnakeApplication {
    public static void main(String[] args) {
        SpringApplication.run(SnakeApplication.class, args);
    }
}