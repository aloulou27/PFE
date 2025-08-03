package com.ali.equipe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients
@SpringBootApplication
public class EquipeApplication {

    public static void main(String[] args) {
        SpringApplication.run(EquipeApplication.class, args);
    }

}
