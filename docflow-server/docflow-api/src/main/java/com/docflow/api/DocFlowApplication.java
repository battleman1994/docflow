package com.docflow.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = "com.docflow")
@EntityScan(basePackages = "com.docflow")
@EnableJpaRepositories(basePackages = "com.docflow")
public class DocFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocFlowApplication.class, args);
    }
}
