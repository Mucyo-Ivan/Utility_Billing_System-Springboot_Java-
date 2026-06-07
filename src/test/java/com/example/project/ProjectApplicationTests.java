package com.example.project;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test: boots the full application context against the configured PostgreSQL
 * database (schema generation, bean wiring, security, and the Task 6 triggers).
 */
@SpringBootTest
class ProjectApplicationTests {

	@Test
	void contextLoads() {
	}
}
