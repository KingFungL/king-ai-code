package com.king.kingaicodeplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.king.kingaicodeplatform.mapper")
public class KingAiCodeplatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(KingAiCodeplatformApplication.class, args);
    }

}
