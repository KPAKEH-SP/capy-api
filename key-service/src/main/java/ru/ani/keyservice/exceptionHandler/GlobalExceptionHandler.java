package ru.ani.keyservice.exceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.ani.keyservice.exception.ChatKeyAlreadyExistsException;
import ru.ani.keyservice.exception.ChatKeyNotFoundException;
import ru.ani.keyservice.exception.PublicKeyNotFoundException;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ChatKeyAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> chatKeyAlreadyExistsException(ChatKeyAlreadyExistsException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ChatKeyNotFoundException.class)
    public ResponseEntity<Map<String, Object>> chatKeyNotFoundException(ChatKeyNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(PublicKeyNotFoundException.class)
    public ResponseEntity<Map<String, Object>> publicChatKeyNotFoundException(PublicKeyNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
