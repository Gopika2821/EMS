
package employee_management.controller.exception;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(DataAccessException.class)
public ResponseEntity<Map<String, String>> handleDatabaseErrors(
        DataAccessException ex) {

    Map<String, String> error = new HashMap<>();

    error.put("error", "Database operation failed. Please try again.");

    return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
}

@ExceptionHandler(DuplicateEmailException.class)
public ResponseEntity<Map<String, String>> handleDuplicateEmail(
        DuplicateEmailException ex) {

    Map<String, String> error = new HashMap<>();
    error.put("error", ex.getMessage());

    return new ResponseEntity<>(error, HttpStatus.CONFLICT);
}
}
