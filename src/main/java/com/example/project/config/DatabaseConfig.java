package com.example.project.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

// Enables JPA repositories and transaction management.
@Configuration
@EnableJpaRepositories(basePackages = "com.example.project.repository")
@EnableTransactionManagement
public class DatabaseConfig {
}
