package com.example.demo.Validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.ConstraintValidatorContext;

@ExtendWith(MockitoExtension.class)
class SchemaMapValidatorJsonTest {
    @InjectMocks
    private SchemaMapValidator validator;

    @Mock
    private JsonSchemaValidator jsonSchemaValidator;

    @Mock
    private AvroSchemaValidator avroSchemaValidator; // will not be called here

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    @BeforeEach
    void setup() {
        // Only stub these for failure cases (move to failure test if strict)
        lenient().when(context.buildConstraintViolationWithTemplate(anyString()))
                .thenReturn(violationBuilder);
        lenient().when(violationBuilder.addConstraintViolation())
                .thenReturn(context);
    }

    @Test
    void isValid_validJsonSchema_shouldReturnTrue() {
        Map<String, Object> schemaMap = Map.of(
            "type", "string",
            "maxLength", 255
        );

        doNothing().when(jsonSchemaValidator).validateSchema(anyString());

        boolean result = validator.isValid(schemaMap, context);
        assertTrue(result);
        
        verify(jsonSchemaValidator).validateSchema(anyString());
        verifyNoInteractions(avroSchemaValidator);
    }

    @Test
    void isValid_invalidJsonSchema_shouldReturnFalse() {
        Map<String, Object> schemaMap = Map.of(
            "type", "string"
        );

        doThrow(new IllegalArgumentException("Invalid JSON Schema"))
            .when(jsonSchemaValidator).validateSchema(anyString());

        boolean result = validator.isValid(schemaMap, context);
        assertFalse(result);

        verify(jsonSchemaValidator).validateSchema(anyString());
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate(contains("Schema validation failed"));
    }

    @Test
    void isValid_nullSchema_shouldReturnFalse() {
        boolean result = validator.isValid(null, context);
        assertFalse(result);

        verifyNoInteractions(jsonSchemaValidator, avroSchemaValidator);
    }
}
