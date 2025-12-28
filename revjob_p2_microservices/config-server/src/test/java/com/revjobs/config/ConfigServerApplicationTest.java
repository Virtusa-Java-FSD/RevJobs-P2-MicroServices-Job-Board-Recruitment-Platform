package com.revjobs.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.profiles.active=native",
    "spring.cloud.config.server.native.search-locations=classpath:/config"
})
class ConfigServerApplicationTest {

    @Test
    void contextLoads() {
        // Test that the application context loads successfully
    }
}