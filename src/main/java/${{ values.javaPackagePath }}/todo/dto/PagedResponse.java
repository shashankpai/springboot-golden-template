package ${{ values.javaPackage }}.todo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Generic wrapper for paginated API responses.
 *
 * @param <T> type of content items
 */
@Schema(description = "Paginated response wrapper")
public record PagedResponse<T>(
    @Schema(description = "Page content") List<T> content,
    @Schema(description = "Current page number (0-based)") int page,
    @Schema(description = "Page size") int size,
    @Schema(description = "Total number of elements") long totalElements,
    @Schema(description = "Total number of pages") int totalPages,
    @Schema(description = "Whether this is the last page") boolean last) {

  public static <T> PagedResponse<T> of(
      List<T> content,
      int page,
      int size,
      long totalElements,
      int totalPages,
      boolean last) {
    return new PagedResponse<>(content, page, size, totalElements, totalPages, last);
  }
}
