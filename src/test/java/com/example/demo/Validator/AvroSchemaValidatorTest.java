package com.example.demo.Validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class AvroSchemaValidatorTest {
    private final AvroSchemaValidator validator = new AvroSchemaValidator();

    @Test
    void testValidSchema() {
        String validSchema = """
            {
              "type": "record",
              "name": "User",
              "fields": [
                {"name": "id", "type": "string"},
                {"name": "age", "type": "int"}
              ]
            }
        """;

        assertDoesNotThrow(() -> validator.validate(validSchema));
    }

    @Test
    void testInvalidSchemaSyntax() {
        String invalidSchema = """
            {
              "type": "record",
              "name": "User"
              "fields": [  // missing comma before "fields"
                {"name": "id", "type": "string"}
              ]
            }
        """;

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(invalidSchema)
        );

        assertTrue(exception.getMessage().contains("Invalid Avro schema"));
    }

    @Test
    void testInvalidSchemaLogic() {
        String invalidSchema = """
            {
              "type": "record",
              "name": "User",
              "fields": [
                {"name": "id", "type": "unknown"}
              ]
            }
        """;

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(invalidSchema)
        );

        assertTrue(exception.getMessage().contains("Invalid Avro schema"));
    }

    @ParameterizedTest 
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\n\t"})
    void testInvalidEdgeCases(String input) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(input)
        );

        assertTrue(exception.getMessage().contains("Invalid Avro schema"));
    }
}
