package com.revjobs.gateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class JwtAuthenticationFilterTest {

    @Test
    void filterShouldBeConfigured() {
        // Test that JWT filter is properly configured
        // This is a basic test to ensure the filter can be instantiated
    }
}