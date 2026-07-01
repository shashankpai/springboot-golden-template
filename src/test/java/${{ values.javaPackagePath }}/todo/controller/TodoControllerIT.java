package ${{ values.javaPackage }}.todo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import ${{ values.javaPackage }}.todo.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Todo API integration tests (H2)")
class TodoControllerIT {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private TodoRepository todoRepository;

  @BeforeEach
  void setUp() {
    todoRepository.deleteAll();
  }

  @Test
  @DisplayName("Full CRUD lifecycle should work end-to-end")
  void fullCrudLifecycle() throws Exception {
    // CREATE
    CreateTodoRequest create = new CreateTodoRequest("Integration test todo", "desc");
    MvcResult createResult =
        mockMvc
            .perform(
                post("/api/v1/todos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(create)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Integration test todo"))
            .andExpect(jsonPath("$.status").value("OPEN"))
            .andReturn();

    long id =
        objectMapper
            .readTree(createResult.getResponse().getContentAsString())
            .get("id")
            .asLong();

    // READ
    mockMvc
        .perform(get("/api/v1/todos/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id));

    // UPDATE
    UpdateTodoRequest update = new UpdateTodoRequest("Updated title", null, TodoStatus.IN_PROGRESS, null);
    mockMvc
        .perform(
            patch("/api/v1/todos/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(update)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Updated title"))
        .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

    // DELETE
    mockMvc.perform(delete("/api/v1/todos/{id}", id)).andExpect(status().isNoContent());

    // VERIFY DELETED
    mockMvc.perform(get("/api/v1/todos/{id}", id)).andExpect(status().isNotFound());

    assertThat(todoRepository.count()).isZero();
  }

  @Test
  @DisplayName("Search with query filter should return matching todos")
  void search_withQueryFilter_shouldReturnMatching() throws Exception {
    mockMvc.perform(post("/api/v1/todos").contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(new CreateTodoRequest("Buy milk", null))));
    mockMvc.perform(post("/api/v1/todos").contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(new CreateTodoRequest("Write report", null))));

    mockMvc
        .perform(get("/api/v1/todos").param("query", "milk"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(1))
        .andExpect(jsonPath("$.content[0].title").value("Buy milk"));
  }

  @Test
  @DisplayName("GET /api/v1/todos/{id} for non-existent todo returns 404 with error body")
  void getById_nonExistent_returns404WithErrorBody() throws Exception {
    mockMvc
        .perform(get("/api/v1/todos/99999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.error").value("Not Found"))
        .andExpect(jsonPath("$.traceId").exists());
  }

  @Test
  @DisplayName("POST /api/v1/todos with blank title returns 400 with field errors")
  void create_blankTitle_returns400WithFieldErrors() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateTodoRequest("", null))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.fieldErrors").isArray())
        .andExpect(jsonPath("$.fieldErrors[0].field").value("title"));
  }
}
