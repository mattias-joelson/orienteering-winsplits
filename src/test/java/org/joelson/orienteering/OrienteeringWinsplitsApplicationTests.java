package org.joelson.orienteering;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrienteeringWinsplitsApplicationTests {

  @Test
  void contextLoads() {}

  @Test
  void mainStartsApplication() {
    assertDoesNotThrow(
        () -> OrienteeringWinsplitsApplication.main(new String[] {"--server.port=0"}));
  }
}
