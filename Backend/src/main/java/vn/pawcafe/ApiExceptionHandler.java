package vn.pawcafe;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts Spring exceptions into a stable JSON body {message, status} so both
 * the Vue client and the automated tests can assert on readable messages.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,Object>> handleStatus(ResponseStatusException ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("message", ex.getReason() == null ? "Yêu cầu không hợp lệ" : ex.getReason());
        body.put("status", ex.getStatus().value());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler({DateTimeParseException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String,Object>> handleBadParam(Exception ex) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("message", "Tham số không hợp lệ");
        body.put("status", 400);
        return ResponseEntity.badRequest().body(body);
    }
}
