package ${{ values.javaPackage }}.todo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.PagedResponse;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import ${{ values.javaPackage }}.todo.exception.TodoNotFoundException;
import ${{ values.javaPackage }}.todo.service.TodoService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TodoController.class)
@DisplayName("TodoController MockMvc tests")
class TodoControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @MockitoBean private TodoService todoService;

  private TodoResponse sampleResponse;

  @BeforeEach
  void setUp() {
    sampleResponse =
        new TodoResponse(
            1L, 0L, "Buy groceries", "Milk, eggs", TodoStatus.OPEN, false,
            Instant.now(), Instant.now());
  }

  @Test
  @DisplayName("POST /api/v1/todos → 201 with Location header")
  void create_shouldReturn201WithLocation() throws Exception {
    when(todoService.create(any())).thenReturn(sampleResponse);

    mockMvc
        .perform(
            post("/api/v1/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateTodoRequest("Buy groceries", "Milk, eggs"))))
        .andExpect(status().isCreated())
        .andExpect(header().string("Location", org.hamcrest.Matchers.containsString("/api/v1/todos/1")))
        .andExpect(jsonPath("$.title").value("Buy groceries"))
        .andExpect(jsonPath("$.status").value("OPEN"));
  }

  @Test
  @DisplayName("POST /api/v1/todos with blank title → 400")
  void create_withBlankTitle_shouldReturn400() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/todos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateTodoRequest("", null))))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("GET /api/v1/todos/{id} → 200")
  void findById_shouldReturn200() throws Exception {
    when(todoService.findById(1L)).thenReturn(sampleResponse);

    mockMvc
        .perform(get("/api/v1/todos/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.title").value("Buy groceries"));
  }

  @Test
  @DisplayName("GET /api/v1/todos/{id} when not found → 404")
  void findById_whenNotFound_shouldReturn404() throws Exception {
    when(todoService.findById(99L)).thenThrow(new TodoNotFoundException(99L));

    mockMvc
        .perform(get("/api/v1/todos/99"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  @DisplayName("GET /api/v1/todos → 200 with paginated results")
  void search_shouldReturn200() throws Exception {
    PagedResponse<TodoResponse> paged =
        PagedResponse.of(List.of(sampleResponse), 0, 20, 1L, 1, true);
    when(todoService.search(any(), any(), any(), any())).thenReturn(paged);

    mockMvc
        .perform(get("/api/v1/todos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.totalElements").value(1));
  }

  @Test
  @DisplayName("PATCH /api/v1/todos/{id} → 200")
  void update_shouldReturn200() throws Exception {
    UpdateTodoRequest updateRequest = new UpdateTodoRequest("Updated", null, null, null);
    when(todoService.update(eq(1L), any())).thenReturn(sampleResponse);

    mockMvc
        .perform(
            patch("/api/v1/todos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));
  }

  @Test
  @DisplayName("DELETE /api/v1/todos/{id} → 204")
  void delete_shouldReturn204() throws Exception {
    mockMvc
        .perform(delete("/api/v1/todos/1"))
        .andExpect(status().isNoContent());
  }

  @Test
  @DisplayName("DELETE /api/v1/todos/{id} when not found → 404")
  void delete_whenNotFound_shouldReturn404() throws Exception {
    doThrow(new TodoNotFoundException(99L)).when(todoService).delete(99L);

    mockMvc
        .perform(delete("/api/v1/todos/99"))
        .andExpect(status().isNotFound());
  }
}
