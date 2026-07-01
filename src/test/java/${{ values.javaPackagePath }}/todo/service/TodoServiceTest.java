package ${{ values.javaPackage }}.todo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.PagedResponse;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import ${{ values.javaPackage }}.todo.exception.TodoNotFoundException;
import ${{ values.javaPackage }}.todo.mapper.TodoMapper;
import ${{ values.javaPackage }}.todo.repository.TodoRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService unit tests")
class TodoServiceTest {

  @Mock private TodoRepository todoRepository;
  @Mock private TodoMapper todoMapper;

  @InjectMocks private TodoService todoService;

  private Todo sampleTodo;
  private TodoResponse sampleResponse;

  @BeforeEach
  void setUp() {
    sampleTodo = new Todo("Buy groceries", "Milk, eggs, bread", TodoStatus.OPEN);
    sampleResponse =
        new TodoResponse(1L, 0L, "Buy groceries", "Milk, eggs, bread", TodoStatus.OPEN, false,
            Instant.now(), Instant.now());
  }

  @Test
  @DisplayName("create() should persist and return a TodoResponse")
  void create_shouldPersistAndReturnResponse() {
    CreateTodoRequest request = new CreateTodoRequest("Buy groceries", "Milk, eggs, bread");
    when(todoMapper.toEntity(request)).thenReturn(sampleTodo);
    when(todoRepository.save(sampleTodo)).thenReturn(sampleTodo);
    when(todoMapper.toResponse(sampleTodo)).thenReturn(sampleResponse);

    TodoResponse result = todoService.create(request);

    assertThat(result).isNotNull();
    assertThat(result.title()).isEqualTo("Buy groceries");
    verify(todoRepository).save(sampleTodo);
  }

  @Test
  @DisplayName("findById() should return TodoResponse when todo exists")
  void findById_shouldReturnResponse_whenTodoExists() {
    when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
    when(todoMapper.toResponse(sampleTodo)).thenReturn(sampleResponse);

    TodoResponse result = todoService.findById(1L);

    assertThat(result).isEqualTo(sampleResponse);
  }

  @Test
  @DisplayName("findById() should throw TodoNotFoundException when todo does not exist")
  void findById_shouldThrow_whenTodoNotFound() {
    when(todoRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> todoService.findById(99L))
        .isInstanceOf(TodoNotFoundException.class)
        .hasMessageContaining("99");
  }

  @Test
  @DisplayName("search() should return a PagedResponse with mapped todos")
  void search_shouldReturnPagedResponse() {
    Pageable pageable = PageRequest.of(0, 10);
    when(todoRepository.search(null, null, null, pageable))
        .thenReturn(new PageImpl<>(List.of(sampleTodo), pageable, 1));
    when(todoMapper.toResponse(sampleTodo)).thenReturn(sampleResponse);

    PagedResponse<TodoResponse> result = todoService.search(null, null, null, pageable);

    assertThat(result.content()).hasSize(1);
    assertThat(result.totalElements()).isEqualTo(1L);
  }

  @Test
  @DisplayName("update() should throw TodoNotFoundException when todo does not exist")
  void update_shouldThrow_whenTodoNotFound() {
    when(todoRepository.findById(99L)).thenReturn(Optional.empty());
    UpdateTodoRequest request = new UpdateTodoRequest("Updated", null, null, null);

    assertThatThrownBy(() -> todoService.update(99L, request))
        .isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  @DisplayName("update() should apply patch and return updated response")
  void update_shouldApplyPatchAndReturn() {
    UpdateTodoRequest request = new UpdateTodoRequest("Updated title", null, TodoStatus.IN_PROGRESS, null);
    when(todoRepository.findById(1L)).thenReturn(Optional.of(sampleTodo));
    when(todoRepository.save(sampleTodo)).thenReturn(sampleTodo);
    when(todoMapper.toResponse(sampleTodo)).thenReturn(sampleResponse);

    TodoResponse result = todoService.update(1L, request);

    verify(todoMapper).updateEntityFromRequest(request, sampleTodo);
    assertThat(result).isNotNull();
  }

  @Test
  @DisplayName("delete() should throw TodoNotFoundException when todo does not exist")
  void delete_shouldThrow_whenTodoNotFound() {
    when(todoRepository.existsById(99L)).thenReturn(false);

    assertThatThrownBy(() -> todoService.delete(99L))
        .isInstanceOf(TodoNotFoundException.class);
  }

  @Test
  @DisplayName("delete() should invoke deleteById when todo exists")
  void delete_shouldDeleteById_whenTodoExists() {
    when(todoRepository.existsById(1L)).thenReturn(true);

    todoService.delete(1L);

    verify(todoRepository).deleteById(1L);
  }
}
