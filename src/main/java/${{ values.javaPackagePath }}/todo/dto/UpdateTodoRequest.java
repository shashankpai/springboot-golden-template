package ${{ values.javaPackage }}.todo.dto;

import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for updating an existing Todo.
 *
 * <p>All fields are optional; only non-null fields are applied (patch semantics).
 */
@Schema(description = "Payload for updating an existing Todo item. All fields are optional.")
public record UpdateTodoRequest(
    @Schema(description = "Updated title", example = "Buy organic groceries")
        @Size(min = 1, max = 255, message = "title must be between 1 and 255 characters")
        String title,
    @Schema(description = "Updated description")
        @Size(max = 2000, message = "description must not exceed 2000 characters")
        String description,
    @Schema(description = "Updated status") TodoStatus status,
    @Schema(description = "Mark as completed") Boolean completed) {}
