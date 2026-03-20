package backend.academy.linktracker.scrapper.api.error;

import backend.academy.linktracker.scrapper.api.dto.ApiErrorResponse;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ChatAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> chatAlreadyExists(ChatAlreadyExistsException e) {
        return build(HttpStatus.CONFLICT, "CHAT_ALREADY_EXISTS", e);
    }

    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> chatNotFound(ChatNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "CHAT_NOT_FOUND", e);
    }

    @ExceptionHandler(LinkAlreadyTrackedException.class)
    public ResponseEntity<ApiErrorResponse> linkAlreadyTracked(LinkAlreadyTrackedException e) {
        return build(HttpStatus.CONFLICT, "LINK_ALREADY_TRACKED", e);
    }

    @ExceptionHandler(LinkNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> linkNotFound(LinkNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, "LINK_NOT_FOUND", e);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiErrorResponse> badRequest(BadRequestException e) {
        return build(HttpStatus.BAD_REQUEST, "BAD_REQUEST", e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldErrorMessage)
                .toList();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ApiErrorResponse(
                        "Некорректные параметры запроса",
                        "VALIDATION_ERROR",
                        e.getClass().getSimpleName(),
                        e.getMessage(),
                        errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> other(Exception e) {
        log.error("unhandled_error", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", e);
    }

    private ResponseEntity<ApiErrorResponse> build(HttpStatus status, String code, Exception e) {
        return ResponseEntity.status(status)
                .body(new ApiErrorResponse(
                        e.getMessage(), code, e.getClass().getSimpleName(), e.getMessage(), List.of()));
    }

    private String toFieldErrorMessage(FieldError error) {
        return error.getField() + ": " + (error.getDefaultMessage() == null ? "invalid" : error.getDefaultMessage());
    }
}
