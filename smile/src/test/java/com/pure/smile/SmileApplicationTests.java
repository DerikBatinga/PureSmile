package com.pure.smile;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SmileApplicationTests {
    @org.springframework.test.context.DynamicPropertySource
    static void banco(org.springframework.test.context.DynamicPropertyRegistry registry) {
        RepositoryIntegrationTests.databaseProperties(registry);
    }

	@Test
	void contextLoads() {
	}

}
