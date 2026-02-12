package com.jasveer.vandingMachine.exception;


import com.jasveer.vandingMachine.dto.CommonDtos;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", ex.getMessage()));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, String>> handleConflict(ConflictException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }


    @ExceptionHandler(InsufficientCashException.class)
    public ResponseEntity<CommonDtos.InsufficientCashError> handleInsufficient(InsufficientCashException ex) {
        return ResponseEntity.badRequest().body(
                new CommonDtos.InsufficientCashError("Insufficient cash", ex.getRequired(), ex.getInserted())
        );
    }

    @ExceptionHandler(OutOfStockException.class)
    public ResponseEntity<CommonDtos.OutOfStockError> handleOutOfStock(OutOfStockException ex) {
        return ResponseEntity.badRequest().body(new CommonDtos.OutOfStockError("Item out of stock"));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(BadRequestException ex) {
        return ResponseEntity.badRequest().body(Map.of("detail", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {

        Map<String, String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fe -> fe.getField(),
                        fe -> fe.getDefaultMessage(),
                        (a, b) -> a
                ));

        return ResponseEntity.badRequest().body(Map.of(
                "detail", "Validation failed",
                "errors", errors
        ));
    }

}
