package com.design.shortenurl;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:context_load;DB_CLOSE_DELAY=-1")
class ShortenurlApplicationTests {

	@Test
	void contextLoads() {
	}

}
