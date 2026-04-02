package ru.ani.chatsservice.exceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.ani.chatsservice.exception.*;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ChatNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleChatNotFoundException(ChatNotFoundException e) {
        return buildResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ChatAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleChatAlreadyExistsException(ChatAlreadyExistsException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(NotChatMemberException.class)
    public ResponseEntity<Map<String, Object>> handleNotChatMemberException(NotChatMemberException e) {
        return buildResponse(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(AlreadyChatMemberException.class)
    public ResponseEntity<Map<String, Object>> handleAlreadyChatMemberException(AlreadyChatMemberException e) {
        return buildResponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(UserKeyNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserKeyNotFoundException(UserKeyNotFoundException e) {
        return buildResponse(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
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
