package ${{ values.javaPackage }}.todo.repository;

import static org.assertj.core.api.Assertions.assertThat;

import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("TodoRepository slice tests")
class TodoRepositoryTest {

  @Autowired private TodoRepository todoRepository;

  @BeforeEach
  void setUp() {
    todoRepository.deleteAll();
    todoRepository.save(new Todo("Alpha", "First todo", TodoStatus.OPEN));
    todoRepository.save(new Todo("Beta", "Second todo", TodoStatus.IN_PROGRESS));
    Todo done = new Todo("Gamma", "Completed todo", TodoStatus.DONE);
    done.setCompleted(true);
    todoRepository.save(done);
  }

  @Test
  @DisplayName("findByCompleted(false) should return only incomplete todos")
  void findByCompleted_false_shouldReturnIncomplete() {
    Page<Todo> page = todoRepository.findByCompleted(false, PageRequest.of(0, 10));
    assertThat(page.getTotalElements()).isEqualTo(2L);
    assertThat(page.getContent()).allMatch(t -> !t.isCompleted());
  }

  @Test
  @DisplayName("findByStatus(DONE) should return only DONE todos")
  void findByStatus_done_shouldReturnDoneTodos() {
    Page<Todo> page = todoRepository.findByStatus(TodoStatus.DONE, PageRequest.of(0, 10));
    assertThat(page.getTotalElements()).isEqualTo(1L);
    assertThat(page.getContent().getFirst().getTitle()).isEqualTo("Gamma");
  }

  @Test
  @DisplayName("search() with query 'alpha' should match by title (case-insensitive)")
  void search_withQuery_shouldMatchByTitle() {
    Page<Todo> page = todoRepository.search("alpha", null, null, PageRequest.of(0, 10));
    assertThat(page.getTotalElements()).isEqualTo(1L);
    assertThat(page.getContent().getFirst().getTitle()).isEqualTo("Alpha");
  }

  @Test
  @DisplayName("search() with status filter should narrow results")
  void search_withStatusFilter_shouldNarrowResults() {
    Page<Todo> page = todoRepository.search(null, TodoStatus.IN_PROGRESS, null, PageRequest.of(0, 10));
    assertThat(page.getTotalElements()).isEqualTo(1L);
    assertThat(page.getContent().getFirst().getStatus()).isEqualTo(TodoStatus.IN_PROGRESS);
  }

  @Test
  @DisplayName("search() with null filters should return all todos")
  void search_withNullFilters_shouldReturnAll() {
    Page<Todo> page = todoRepository.search(null, null, null, PageRequest.of(0, 10));
    assertThat(page.getTotalElements()).isEqualTo(3L);
  }

  @Test
  @DisplayName("countByCompleted(true) should return count of completed todos")
  void countByCompleted_shouldReturnCorrectCount() {
    assertThat(todoRepository.countByCompleted(true)).isEqualTo(1L);
    assertThat(todoRepository.countByCompleted(false)).isEqualTo(2L);
  }
}
