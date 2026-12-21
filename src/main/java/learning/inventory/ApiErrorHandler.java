package learning.inventory;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;

/**
 * Central error handling: controllers remain focused on HTTP routing.
 * Never return internal stack traces or SQL exception details to callers.
 */
@RestControllerAdvice
public class ApiErrorHandler {
    /** Serialized to JSON with these three named properties. */
    public record ErrorBody(String code, String message, Map<String, String> fieldErrors) {}

    /** Map service-level business failures to their intended HTTP responses. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorBody> handleBusinessError(ApiException error) {
        return ResponseEntity.status(error.status())
                .body(new ErrorBody(error.code(), error.getMessage(), Map.of()));
    }

    /** @Valid rejects request fields before the controller method executes. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValidation(MethodArgumentNotValidException error) {
        Map<String, String> fields = new LinkedHashMap<>();
        error.getBindingResult().getFieldErrors().forEach(field ->
                fields.putIfAbsent(field.getField(), field.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new ErrorBody("VALIDATION_FAILED", "Check the request fields.", fields));
    }

    /** Invalid JSON, enum values or URL parameters produce 400 rather than 500. */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorBody> handleInvalidInput(Exception error) {
        return ResponseEntity.badRequest()
                .body(new ErrorBody("BAD_REQUEST", "Invalid JSON or parameter value.", Map.of()));
    }

    /** Unique constraints also protect against duplicate requests racing one another. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorBody> handleConstraint(DataIntegrityViolationException error) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorBody("CONFLICT", "Database constraint rejected this operation.", Map.of()));
    }

    /** A lock acquisition failure means the operation could not complete; retry later. */
    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ErrorBody> handleLock(PessimisticLockingFailureException error) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorBody("CONFLICT", "Resource is busy. Try again.", Map.of()));
    }
}
