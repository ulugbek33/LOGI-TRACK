package uz.pdp.logitrack.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import uz.pdp.logitrack.dto.error.ErrorDTO;
import uz.pdp.logitrack.dto.error.FieldErrorDTO;
import uz.pdp.logitrack.exceptions.EntityAlreadyException;
import uz.pdp.logitrack.exceptions.EntityNotFoundException;
import uz.pdp.logitrack.exceptions.PasswordIncorrectException;

import java.util.List;

@Service
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handle(MethodArgumentNotValidException ex) {

        List<FieldErrorDTO> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldErrorDTO(error.getField(), error.getDefaultMessage()))
                .toList();

        ErrorDTO error = new ErrorDTO(
                HttpStatus.BAD_REQUEST.value(),
                "Validation failed"
        );

        error.setFieldErrors(errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(value = EntityAlreadyException.class)
    public ResponseEntity<ErrorDTO> handle(EntityAlreadyException ex) {

        ErrorDTO error = new ErrorDTO(
                ex.getStatus().value(),
                ex.getMessage()
        );

        return ResponseEntity.status(ex.getStatus()).body(error);
    }

    @ExceptionHandler(value = EntityNotFoundException.class)
    public ResponseEntity<ErrorDTO> handle(EntityNotFoundException ex) {

        ErrorDTO error = new ErrorDTO(
                ex.getStatus().value(),
                ex.getMessage()
        );

        return ResponseEntity.status(ex.getStatus()).body(error);
    }

    @ExceptionHandler(value = PasswordIncorrectException.class)
    public ResponseEntity<ErrorDTO> handle(PasswordIncorrectException ex) {

        ErrorDTO error = new ErrorDTO(
                ex.getStatus().value(),
                ex.getMessage()
        );

        return ResponseEntity.status(ex.getStatus()).body(error);
    }

    @ExceptionHandler(value = SecurityException.class)
    public ResponseEntity<ErrorDTO> handle(SecurityException ex) {

        ErrorDTO error = new ErrorDTO(
                403,
                ex.getMessage()
        );

        return ResponseEntity.status(403).body(error);
    }

    @ExceptionHandler(value = RuntimeException.class)
    public ResponseEntity<ErrorDTO> handle(RuntimeException ex) {

        ErrorDTO error = new ErrorDTO(
                500,
                "Internal server error: " + ex.getMessage()
        );

        return ResponseEntity.status(500).body(error);
    }


}
