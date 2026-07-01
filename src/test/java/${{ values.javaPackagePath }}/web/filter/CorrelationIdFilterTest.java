package ${{ values.javaPackage }}.web.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ${{ values.javaPackage }}.todo.repository.TodoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("CorrelationIdFilter integration tests")
class CorrelationIdFilterTest {

  @Autowired private MockMvc mockMvc;

  @Test
  @DisplayName("Request without X-Correlation-Id header should have one generated in response")
  void noCorrelationIdHeader_shouldGenerateOne() throws Exception {
    MvcResult result =
        mockMvc
            .perform(get("/api/v1/todos"))
            .andExpect(status().isOk())
            .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
            .andReturn();

    String correlationId = result.getResponse().getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
    assertThat(correlationId).isNotBlank();
  }

  @Test
  @DisplayName("Request with X-Correlation-Id header should echo it back in the response")
  void withCorrelationIdHeader_shouldEchoBack() throws Exception {
    String correlationId = "test-correlation-id-abc123";
    mockMvc
        .perform(get("/api/v1/todos").header(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId))
        .andExpect(status().isOk())
        .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, correlationId));
  }
}
