package com.gabriel.workshop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class WorkshopApplicationTests {

  @Test
  @DisplayName("A aplicação sobe com todas as peças ligadas")
  void contextLoads() {
  }
}
