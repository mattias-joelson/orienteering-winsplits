package org.joelson.orienteering.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class OrienteeringExceptionHandlerTest {

  public static final String RUNNER_NOT_FOUND_MESSAGE = "Runner not found";

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new OrienteeringExceptionHandler())
            .build();
  }

  @Test
  void handleElementDoesNotExistReturnsNotFoundProblemDetail() throws Exception {
    mockMvc
        .perform(get("/test/not-found").accept(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.detail").value(RUNNER_NOT_FOUND_MESSAGE));
  }

  @RestController
  static class TestController {

    @GetMapping("/test/not-found")
    void throwNotFound() {
      throw new ElementNotFoundException(RUNNER_NOT_FOUND_MESSAGE);
    }
  }
}
