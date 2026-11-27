package com.murilodcosta.skriwo;

import com.murilodcosta.skriwo.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class SkriwoApplicationTests {

    @Test
    void contextLoads() {
    }

}
