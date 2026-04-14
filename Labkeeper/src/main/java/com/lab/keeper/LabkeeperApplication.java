package com.lab.keeper;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.lab.keeper.mapper")
@EnableScheduling
public class LabkeeperApplication {
    public static void main(String[] args) {
        SpringApplication.run(LabkeeperApplication.class, args);
    }
}
