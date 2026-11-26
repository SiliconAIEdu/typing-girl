package com.lab;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lab.modules.*.mapper")
public class TypingGirlApplication {

    public static void main(String[] args) {
        SpringApplication.run(TypingGirlApplication.class, args);
    }

}
