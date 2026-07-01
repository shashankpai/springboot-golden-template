package ${{ values.javaPackage }}.exception;

import ${{ values.javaPackage }}.todo.exception.TodoNotFoundException;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Centralised HTTP error handling for all controllers.
 *
 * <p>Translates domain exceptions and Spring validation errors into consistent {@link ErrorResponse}
 * payloads. Trace IDs from Micrometer Tracing are included so errors can be correlated with
 * distributed traces.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  private final Tracer tracer;

  public GlobalExceptionHandler(Tracer tracer) {
    this.tracer = tracer;
  }

  @ExceptionHandler(TodoNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(
      TodoNotFoundException ex, HttpServletRequest request) {
    log.warn("Todo not found: id={}", ex.getId());
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(buildError(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request, List.of()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    List<ErrorResponse.FieldError> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream()
            .map(
                fe ->
                    new ErrorResponse.FieldError(
                        fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage()))
            .toList();
    log.warn("Validation failed: {} field errors", fieldErrors.size());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(
            buildError(
                HttpStatus.BAD_REQUEST,
                "Validation Failed",
                "Request validation failed",
                request,
                fieldErrors));
  }

  @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
  public ResponseEntity<ErrorResponse> handleOptimisticLock(
      ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
    log.warn("Optimistic lock conflict: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(
            buildError(
                HttpStatus.CONFLICT,
                "Conflict",
                "The resource was modified by another request. Please retry.",
                request,
                List.of()));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
    log.error("Unexpected error: {}", ex.getMessage(), ex);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(
            buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected error occurred. Please contact support.",
                request,
                List.of()));
  }

  private ErrorResponse buildError(
      HttpStatus status,
      String error,
      String message,
      HttpServletRequest request,
      List<ErrorResponse.FieldError> fieldErrors) {
    String traceId =
        tracer.currentSpan() != null ? tracer.currentSpan().context().traceId() : "unknown";
    return new ErrorResponse(
        status.value(), error, message, request.getRequestURI(), traceId, Instant.now(), fieldErrors);
  }
}
