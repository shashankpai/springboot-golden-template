package ${{ values.javaPackage }}.todo.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = {TodoMapperImpl.class})
@ActiveProfiles("test")
@DisplayName("TodoMapper unit tests")
class TodoMapperTest {

  @Autowired private TodoMapper todoMapper;

  @Test
  @DisplayName("toEntity() should map title and description; status defaults to OPEN")
  void toEntity_shouldMapFieldsAndDefaultStatus() {
    CreateTodoRequest request = new CreateTodoRequest("Write tests", "All the tests");

    Todo entity = todoMapper.toEntity(request);

    assertThat(entity.getTitle()).isEqualTo("Write tests");
    assertThat(entity.getDescription()).isEqualTo("All the tests");
    assertThat(entity.getStatus()).isEqualTo(TodoStatus.OPEN);
    assertThat(entity.isCompleted()).isFalse();
    assertThat(entity.getId()).isNull();
    assertThat(entity.getVersion()).isNull();
  }

  @Test
  @DisplayName("toResponse() should map all entity fields to the DTO")
  void toResponse_shouldMapAllFields() {
    Todo todo = new Todo("Write tests", "All the tests", TodoStatus.IN_PROGRESS);

    TodoResponse response = todoMapper.toResponse(todo);

    assertThat(response.title()).isEqualTo("Write tests");
    assertThat(response.description()).isEqualTo("All the tests");
    assertThat(response.status()).isEqualTo(TodoStatus.IN_PROGRESS);
    assertThat(response.completed()).isFalse();
  }

  @Test
  @DisplayName("updateEntityFromRequest() should apply only non-null fields (patch semantics)")
  void updateEntityFromRequest_shouldApplyOnlyNonNullFields() {
    Todo todo = new Todo("Original title", "Original desc", TodoStatus.OPEN);
    UpdateTodoRequest request = new UpdateTodoRequest("New title", null, TodoStatus.DONE, true);

    todoMapper.updateEntityFromRequest(request, todo);

    assertThat(todo.getTitle()).isEqualTo("New title");
    assertThat(todo.getDescription()).isEqualTo("Original desc");
    assertThat(todo.getStatus()).isEqualTo(TodoStatus.DONE);
    assertThat(todo.isCompleted()).isTrue();
  }

  @Test
  @DisplayName("updateEntityFromRequest() with all-null request should not change entity")
  void updateEntityFromRequest_withAllNull_shouldNotModifyEntity() {
    Todo todo = new Todo("Keep me", "Keep desc", TodoStatus.OPEN);
    UpdateTodoRequest noop = new UpdateTodoRequest(null, null, null, null);

    todoMapper.updateEntityFromRequest(noop, todo);

    assertThat(todo.getTitle()).isEqualTo("Keep me");
    assertThat(todo.getDescription()).isEqualTo("Keep desc");
    assertThat(todo.getStatus()).isEqualTo(TodoStatus.OPEN);
  }
}
