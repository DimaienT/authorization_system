package com.authapp.exception;

import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserAlreadyExistsException.class) ResponseEntity<ErrorResponse> exists(UserAlreadyExistsException e) { return error(e.getMessage(), HttpStatus.CONFLICT); }
    @ExceptionHandler(BusinessConflictException.class) ResponseEntity<ErrorResponse> conflict(BusinessConflictException e) { return error(e.getMessage(), HttpStatus.CONFLICT); }
    @ExceptionHandler(UserNotFoundException.class) ResponseEntity<ErrorResponse> missing(UserNotFoundException e) { return error(e.getMessage(), HttpStatus.NOT_FOUND); }
    @ExceptionHandler(AuthenticationException.class) ResponseEntity<ErrorResponse> auth(AuthenticationException e) { return error(e.getMessage(), HttpStatus.UNAUTHORIZED); }
    @ExceptionHandler(IpBlockedException.class) ResponseEntity<ErrorResponse> blocked(IpBlockedException e) { return error(e.getMessage(), HttpStatus.TOO_MANY_REQUESTS); }
    @ExceptionHandler(ValidationException.class) ResponseEntity<ErrorResponse> validation(ValidationException e) { return error(e.getMessage(), HttpStatus.BAD_REQUEST); }
    @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ErrorResponse> invalid(MethodArgumentNotValidException e) {
        FieldError f = e.getBindingResult().getFieldError(); return error(f == null ? "Некорректные данные" : f.getDefaultMessage(), HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(Exception.class) ResponseEntity<ErrorResponse> other(Exception e) { return error("Внутренняя ошибка сервера", HttpStatus.INTERNAL_SERVER_ERROR); }
    private ResponseEntity<ErrorResponse> error(String m, HttpStatus s) { return ResponseEntity.status(s).body(new ErrorResponse(m, s.value())); }
}
