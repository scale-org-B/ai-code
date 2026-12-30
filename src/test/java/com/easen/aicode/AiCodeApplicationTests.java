package com.easen.aicode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@EnabledIfSystemProperty(named = "run.integration.tests", matches = "true")
class AiCodeApplicationTests {

    @Test
    void contextLoads() {
    }

}
