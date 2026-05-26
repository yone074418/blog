package com.example.blog;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.example.blog.mapper")
@SpringBootApplication
public class BlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(BlogApplication.class, args);
    }
}
//eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJjb2RlcjEiLCJ1c2VySWQiOjIwNTgwNjY0MTQ3NTI4NzA0MDEsImlhdCI6MTc3OTgwMjEwMCwiZXhwIjoxNzc5ODg4NTAwfQ.mNnNORrKWM4j61hmbSj_fLLhfNYKHUGZaB7O0EyDaFs