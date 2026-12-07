package com.example.demo.Exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

class GlobalExceptionHandlerTest {
  
    @Test
    void handleValidationErrors_shouldReturnBadRequestAndFieldErrors() {
        // Mock BindingResult to return one field error
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "fieldName", "must not be blank");

        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        // Mock MethodArgumentNotValidException with the BindingResult
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleValidationErrors(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        // Cast "errors" as List<String> now
        List<String> errors = (List<String>) response.getBody().get("errors");
        assertNotNull(errors);
        assertEquals(1, errors.size());
        assertEquals("must not be blank", errors.get(0));
    }

    @Test
    void handleValidationErrors_withFieldErrors_returnsErrorMessages() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "field", "must not be blank");

        when(bindingResult.hasFieldErrors()).thenReturn(true);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleValidationErrors(ex);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);

        List<?> errors = (List<?>) body.get("errors");
        assertNotNull(errors);
        assertFalse(errors.isEmpty());
        assertEquals("must not be blank", errors.get(0));
    }

    @Test
    void handleValidationErrors_withoutFieldErrors_returnsEmptyErrorsList() {
        BindingResult bindingResult = mock(BindingResult.class);

        when(bindingResult.hasFieldErrors()).thenReturn(false);

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleValidationErrors(ex);

        assertEquals(400, response.getStatusCode().value());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);

        List<?> errors = (List<?>) body.get("errors");
        assertNotNull(errors);
        assertTrue(errors.isEmpty());
    }

    @Test
    void handleConstraintViolation_shouldReturnBadRequestAndErrorMessage() {
        // Mock a ConstraintViolation with a message
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getMessage()).thenReturn("Invalid value");

        Set<ConstraintViolation<?>> violations = Set.of(violation);

        // Mock the exception
        ConstraintViolationException ex = mock(ConstraintViolationException.class);
        when(ex.getConstraintViolations()).thenReturn(violations);

        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<Map<String, Object>> response = handler.handleConstraintViolation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().containsKey("errors"));

        List<String> errors = (List<String>) response.getBody().get("errors");
        assertEquals(1, errors.size());
        assertEquals("Invalid value", errors.get(0));
    }

    @Test
    void handleIllegalArgument_shouldReturnBadRequestAndErrorMessage() {
        IllegalArgumentException ex = new IllegalArgumentException("Illegal argument");

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Illegal argument", body.get("error"));
    }

    @Test
    void handleTopicNotFound_shouldReturnNotFoundAndErrorMessage() {
        TopicNotFoundException ex = new TopicNotFoundException("Topic not found");

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleTopicNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Topic not found", body.get("error"));
    }

    @Test
    void handleDuplicate_shouldReturnConflictAndErrorMessage() {
        DuplicateTopic ex = new DuplicateTopic("Duplicate topic");

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<Map<String, Object>> response = handler.handleDuplicate(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("Duplicate topic", body.get("error"));
    }
}