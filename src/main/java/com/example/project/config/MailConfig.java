package com.example.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * JavaMailSender is auto-configured from application.properties. Email sending is performed
 * asynchronously (see {@code @Async} on EmailService methods) so notifications never block
 * the HTTP request handling billing/payments/readings.
 */
@Configuration
@EnableAsync
public class MailConfig {

	@Bean(name = "emailExecutor")
	public Executor emailExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(2);
		executor.setMaxPoolSize(5);
		executor.setQueueCapacity(100);
		executor.setThreadNamePrefix("email-");
		executor.initialize();
		return executor;
	}
}
