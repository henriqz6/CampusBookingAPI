package br.com.henrique.campusbooking.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.time.Instant;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    public record ErrorResponse(String code, String message, List<String> details, Instant timestamp, String path) {}
    @ExceptionHandler(ApiException.class) ResponseEntity<ErrorResponse> api(ApiException ex, HttpServletRequest request) { return ResponseEntity.status(ex.getStatus()).body(error(ex.getCode(), ex.getMessage(), List.of(), request)); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex, HttpServletRequest request) { List<String> details = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage()).toList(); return ResponseEntity.badRequest().body(error("VALIDATION_ERROR", "Dados inválidos", details, request)); }
    @ExceptionHandler(ConstraintViolationException.class) ResponseEntity<ErrorResponse> constraint(ConstraintViolationException ex, HttpServletRequest request) { List<String> details = ex.getConstraintViolations().stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).toList(); return ResponseEntity.badRequest().body(error("VALIDATION_ERROR", "Parâmetros inválidos", details, request)); }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class}) ResponseEntity<ErrorResponse> malformed(Exception ex, HttpServletRequest request) { return ResponseEntity.badRequest().body(error("MALFORMED_REQUEST", "Requisição malformada ou parâmetro inválido", List.of(), request)); }
    @ExceptionHandler(DataIntegrityViolationException.class) ResponseEntity<ErrorResponse> integrity(DataIntegrityViolationException ex, HttpServletRequest request) { return ResponseEntity.status(409).body(error("DATA_CONFLICT", "A operação viola uma restrição de integridade", List.of(), request)); }
    @ExceptionHandler(AccessDeniedException.class) ResponseEntity<ErrorResponse> denied(AccessDeniedException ex, HttpServletRequest request) { return ResponseEntity.status(403).body(error("ACCESS_DENIED", "Você não possui permissão para esta operação", List.of(), request)); }
    @ExceptionHandler(AuthenticationException.class) ResponseEntity<ErrorResponse> authentication(AuthenticationException ex, HttpServletRequest request) { return ResponseEntity.status(401).body(error("INVALID_CREDENTIALS", "E-mail ou senha inválidos", List.of(), request)); }
    @ExceptionHandler(Exception.class) ResponseEntity<ErrorResponse> unexpected(Exception ex, HttpServletRequest request) { return ResponseEntity.status(500).body(error("INTERNAL_ERROR", "Ocorreu um erro interno", List.of(), request)); }
    private ErrorResponse error(String code, String message, List<String> details, HttpServletRequest request) { return new ErrorResponse(code, message, details, Instant.now(), request.getRequestURI()); }
}
