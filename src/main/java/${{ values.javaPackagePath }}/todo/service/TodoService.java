package ${{ values.javaPackage }}.todo.service;

import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.PagedResponse;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.Todo;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import ${{ values.javaPackage }}.todo.exception.TodoNotFoundException;
import ${{ values.javaPackage }}.todo.mapper.TodoMapper;
import ${{ values.javaPackage }}.todo.repository.TodoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Core business logic for Todo management.
 *
 * <p>All public methods are transactional. Read-only methods use {@code readOnly = true} for
 * performance. Business rules are enforced here; the controller layer only handles HTTP concerns.
 */
@Service
@Transactional(readOnly = true)
public class TodoService {

  private static final Logger log = LoggerFactory.getLogger(TodoService.class);

  private final TodoRepository todoRepository;
  private final TodoMapper todoMapper;

  public TodoService(TodoRepository todoRepository, TodoMapper todoMapper) {
    this.todoRepository = todoRepository;
    this.todoMapper = todoMapper;
  }

  /**
   * Creates a new Todo.
   *
   * @param request creation payload
   * @return the persisted todo as a response DTO
   */
  @Transactional
  public TodoResponse create(CreateTodoRequest request) {
    log.info("Creating todo with title='{}'", request.title());
    Todo todo = todoMapper.toEntity(request);
    Todo saved = todoRepository.save(todo);
    log.info("Created todo id={}", saved.getId());
    return todoMapper.toResponse(saved);
  }

  /**
   * Returns a single Todo by id.
   *
   * @param id todo identifier
   * @return todo response DTO
   * @throws TodoNotFoundException if no todo with the given id exists
   */
  public TodoResponse findById(Long id) {
    log.debug("Fetching todo id={}", id);
    return todoRepository
        .findById(id)
        .map(todoMapper::toResponse)
        .orElseThrow(() -> new TodoNotFoundException(id));
  }

  /**
   * Searches todos with optional filters.
   *
   * @param query free-text search across title/description; {@code null} = no filter
   * @param status status filter; {@code null} = no filter
   * @param completed completion filter; {@code null} = no filter
   * @param pageable pagination and sorting specification
   * @return a paginated response of matching todos
   */
  public PagedResponse<TodoResponse> search(
      String query, TodoStatus status, Boolean completed, Pageable pageable) {
    log.debug("Searching todos query='{}', status={}, completed={}", query, status, completed);
    Page<Todo> page = todoRepository.search(query, status, completed, pageable);
    return PagedResponse.of(
        page.getContent().stream().map(todoMapper::toResponse).toList(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.isLast());
  }

  /**
   * Updates an existing Todo using patch semantics (only non-null fields are applied).
   *
   * @param id todo identifier
   * @param request update payload
   * @return updated todo response DTO
   * @throws TodoNotFoundException if no todo with the given id exists
   */
  @Transactional
  public TodoResponse update(Long id, UpdateTodoRequest request) {
    log.info("Updating todo id={}", id);
    Todo todo = todoRepository.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
    todoMapper.updateEntityFromRequest(request, todo);
    Todo saved = todoRepository.save(todo);
    log.info("Updated todo id={} version={}", saved.getId(), saved.getVersion());
    return todoMapper.toResponse(saved);
  }

  /**
   * Deletes a Todo by id.
   *
   * @param id todo identifier
   * @throws TodoNotFoundException if no todo with the given id exists
   */
  @Transactional
  public void delete(Long id) {
    log.info("Deleting todo id={}", id);
    if (!todoRepository.existsById(id)) {
      throw new TodoNotFoundException(id);
    }
    todoRepository.deleteById(id);
    log.info("Deleted todo id={}", id);
  }
}
