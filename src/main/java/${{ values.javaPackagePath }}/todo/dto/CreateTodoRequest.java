package ${{ values.javaPackage }}.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new Todo.
 *
 * <p>Records are preferred for immutable request/response data. Validation annotations enforce
 * business constraints before the request reaches the service layer.
 */
@Schema(description = "Payload for creating a new Todo item")
public record CreateTodoRequest(
    @Schema(description = "Short title for the Todo", example = "Buy groceries")
        @NotBlank(message = "title must not be blank")
        @Size(min = 1, max = 255, message = "title must be between 1 and 255 characters")
        String title,
    @Schema(description = "Optional detailed description", example = "Milk, eggs, bread")
        @Size(max = 2000, message = "description must not exceed 2000 characters")
        String description) {}
