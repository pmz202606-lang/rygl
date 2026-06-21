package com.researchteam;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.researchteam.infrastructure.mapper")
public class ResearchTeamApplication {
    public static void main(String[] args) {
        SpringApplication.run(ResearchTeamApplication.class, args);
    }
}

