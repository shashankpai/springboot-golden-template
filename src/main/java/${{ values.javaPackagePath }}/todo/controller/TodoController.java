package ${{ values.javaPackage }}.todo.controller;

import ${{ values.javaPackage }}.todo.dto.CreateTodoRequest;
import ${{ values.javaPackage }}.todo.dto.PagedResponse;
import ${{ values.javaPackage }}.todo.dto.TodoResponse;
import ${{ values.javaPackage }}.todo.dto.UpdateTodoRequest;
import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import ${{ values.javaPackage }}.todo.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST controller for Todo CRUD operations.
 *
 * <p>All business logic is delegated to {@link TodoService}. This class only handles HTTP
 * concerns: request binding, validation triggering, status codes, and Location headers.
 */
@RestController
@RequestMapping("/api/v1/todos")
@Tag(name = "Todos", description = "CRUD and search operations for Todo items")
public class TodoController {

  private final TodoService todoService;

  public TodoController(TodoService todoService) {
    this.todoService = todoService;
  }

  @Operation(summary = "Create a new Todo")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Todo created"),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content = @Content(schema = @Schema(implementation = ${{ values.javaPackage }}.exception.ErrorResponse.class)))
  })
  @PostMapping
  public ResponseEntity<TodoResponse> create(@Valid @RequestBody CreateTodoRequest request) {
    TodoResponse response = todoService.create(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(response.id())
            .toUri();
    return ResponseEntity.created(location).body(response);
  }

  @Operation(summary = "Get a Todo by ID")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Todo found"),
    @ApiResponse(responseCode = "404", description = "Todo not found")
  })
  @GetMapping("/{id}")
  public ResponseEntity<TodoResponse> findById(
      @Parameter(description = "Todo ID") @PathVariable Long id) {
    return ResponseEntity.ok(todoService.findById(id));
  }

  @Operation(summary = "Search and list Todos with optional filters")
  @ApiResponse(responseCode = "200", description = "Paginated list of todos")
  @GetMapping
  public ResponseEntity<PagedResponse<TodoResponse>> search(
      @Parameter(description = "Free-text search on title/description") @RequestParam(required = false) String query,
      @Parameter(description = "Filter by status") @RequestParam(required = false) TodoStatus status,
      @Parameter(description = "Filter by completion") @RequestParam(required = false) Boolean completed,
      @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Page size (max 100)") @RequestParam(defaultValue = "20") int size,
      @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
      @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

    int clampedSize = Math.min(size, 100);
    Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
    Pageable pageable = PageRequest.of(page, clampedSize, sort);

    return ResponseEntity.ok(todoService.search(query, status, completed, pageable));
  }

  @Operation(summary = "Partially update a Todo (patch semantics)")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Todo updated"),
    @ApiResponse(responseCode = "404", description = "Todo not found"),
    @ApiResponse(responseCode = "409", description = "Optimistic lock conflict")
  })
  @PatchMapping("/{id}")
  public ResponseEntity<TodoResponse> update(
      @Parameter(description = "Todo ID") @PathVariable Long id,
      @Valid @RequestBody UpdateTodoRequest request) {
    return ResponseEntity.ok(todoService.update(id, request));
  }

  @Operation(summary = "Delete a Todo")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Todo deleted"),
    @ApiResponse(responseCode = "404", description = "Todo not found")
  })
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(
      @Parameter(description = "Todo ID") @PathVariable Long id) {
    todoService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
