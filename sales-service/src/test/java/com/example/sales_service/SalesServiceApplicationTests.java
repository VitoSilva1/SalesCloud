package com.example.sales_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "AWS_SQS_QUEUE_URL=")
class SalesServiceApplicationTests {

	@Autowired
	private Environment environment;

	@Test
	void contextLoads() {
	}

	@Test
	void exposesSqsQueueUrlThroughAnInternalProperty() {
		org.assertj.core.api.Assertions.assertThat(environment.containsProperty("app.sqs.queue-url")).isTrue();
	}

}
