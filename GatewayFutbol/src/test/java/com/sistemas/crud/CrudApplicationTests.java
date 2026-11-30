package com.sistemas.crud;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.config.enabled=false"})
class CrudApplicationTests {

	@Test
	void contextLoads() {
	}

}
