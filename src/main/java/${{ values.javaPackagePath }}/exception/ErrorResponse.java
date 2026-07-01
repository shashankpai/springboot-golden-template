package ${{ values.javaPackage }}.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

/**
 * RFC 7807-inspired error response structure.
 *
 * <p>Returned for all error conditions from the global exception handler. The {@code traceId} field
 * allows correlation with distributed tracing systems.
 */
@Schema(description = "RFC 7807-style error response")
public record ErrorResponse(
    @Schema(description = "HTTP status code") int status,
    @Schema(description = "Short error category") String error,
    @Schema(description = "Human-readable error message") String message,
    @Schema(description = "Request path that triggered the error") String path,
    @Schema(description = "Correlation / trace ID for log lookup") String traceId,
    @Schema(description = "Timestamp of the error (UTC)") Instant timestamp,
    @Schema(description = "Field-level validation errors (if any)") List<FieldError> fieldErrors) {

  /** Individual field-level validation violation. */
  @Schema(description = "A single field validation error")
  public record FieldError(
      @Schema(description = "Field name") String field,
      @Schema(description = "Rejected value") Object rejectedValue,
      @Schema(description = "Reason for rejection") String message) {}
}
