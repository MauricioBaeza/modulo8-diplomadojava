package com.store.exception;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.store.model.dto.response.ErrorResponseDto;

@RestControllerAdvice 
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleNotFound(ResourceNotFoundException ex) {
        ErrorResponseDto error = buildErrorResponse(
            HttpStatus.NOT_FOUND,
            "Recurso no encontrado",
            Map.of("message", List.of(ex.getMessage()))
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(AccountErrorException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountError(AccountErrorException ex) {
        ErrorResponseDto error = buildErrorResponse(
            HttpStatus.UNPROCESSABLE_CONTENT, 
            "No se puede relizar la operacion", 
            Map.of("message", List.of(ex.getMessage()))
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(error);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponseDto error = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Solicitud invalida",
            Map.of("message", List.of(ex.getMessage()))
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleDeniedAcces(AccessDeniedException ex) {
        ErrorResponseDto error = buildErrorResponse(
            HttpStatus.FORBIDDEN,
            "Sin permisos",
            Map.of("message", List.of(ex.getMessage()))
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, List<String>> errors = new HashMap<>();

        ex.getBindingResult()
        .getFieldErrors()
        .forEach(error ->
            errors.computeIfAbsent(error.getField(), key -> new ArrayList<>())
                  .add(error.getDefaultMessage())
        );

        ErrorResponseDto error = buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Informacion invalida",
            errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);

    }

    private ErrorResponseDto buildErrorResponse(HttpStatus status, String error, Map<String, List<String>> validationErrors) {
        return new ErrorResponseDto(
            status.value(),
            error,
            validationErrors,
            LocalDateTime.now()
        );
    }

}