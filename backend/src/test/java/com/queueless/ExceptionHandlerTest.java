package com.queueless;

import com.queueless.api.ExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

// T-P3-04 / REQ-024, REQ-049, REQ-058
class ExceptionHandlerTest {
  @Test void unexpectedErrorsReturnOnlyTheGenericHttp500Envelope() throws Exception {
    MockMvc mvc=standaloneSetup(new UnexpectedErrorController())
      .setControllerAdvice(new ExceptionHandler())
      .build();

    var response=mvc.perform(get("/test/unexpected"))
      .andExpect(status().isInternalServerError())
      .andExpect(jsonPath("$.error").value("INTERNAL_ERROR"))
      .andExpect(jsonPath("$.message").value("An unexpected error occurred."))
      .andReturn().getResponse();

    String body=response.getContentAsString();
    assertFalse(body.contains("distinctive test-only exception details"));
  }

  @RestController
  static class UnexpectedErrorController {
    @GetMapping("/test/unexpected")
    public String unexpected() {
      throw new IllegalStateException("distinctive test-only exception details");
    }
  }
}
