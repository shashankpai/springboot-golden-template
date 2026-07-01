package ${{ values.javaPackage }}.todo.dto;

import ${{ values.javaPackage }}.todo.entity.TodoStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

/** Response DTO representing a Todo item returned to API consumers. */
@Schema(description = "Todo item representation returned from the API")
public record TodoResponse(
    @Schema(description = "Unique identifier", example = "1") Long id,
    @Schema(description = "Optimistic lock version") Long version,
    @Schema(description = "Title") String title,
    @Schema(description = "Description") String description,
    @Schema(description = "Current status") TodoStatus status,
    @Schema(description = "Whether the todo is completed") boolean completed,
    @Schema(description = "Creation timestamp (UTC)") Instant createdAt,
    @Schema(description = "Last update timestamp (UTC)") Instant updatedAt) {}
