package com.medslot.medslot_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.medslot")
@EnableJpaRepositories(basePackages = "com.medslot.repository")
@EntityScan(basePackages = "com.medslot.entity")
public class MedslotBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedslotBackendApplication.class, args);
    }
}