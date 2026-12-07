package com.example.demo.Validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class JsonSchemaValidatorTest {
    private final JsonSchemaValidator validator = new JsonSchemaValidator();

    @Test
    void testValidJsonSchema() {
        String validSchema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "properties": {
                "name": { "type": "string" },
                "age": { "type": "integer" }
              },
              "required": ["name"]
            }
        """;

        assertDoesNotThrow(() -> validator.validateSchema(validSchema));
    }

    @Test
    void testInvalidJsonSchemaSyntax() {
        String invalidSchema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object"
              "properties": {
                "name": { "type": "string" }
              }
            }
        """; // missing comma after "object"

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validateSchema(invalidSchema)
        );

        assertEquals("Invalid JSON Schema", exception.getMessage());
    }

    @Test
    void testMalformedSchemaShouldBeRejected() {
        // Missing closing brace, clearly broken JSON
        String malformedJson = """
            {
            "$schema": "https://json-schema.org/draft/2020-12/schema",
            "type": "object",
            "properties": {
                "id": { "type": "integer" }
            }
        """; // syntax error

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validateSchema(malformedJson)
        );

        assertEquals("Invalid JSON Schema", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\n", "\t"})
    void testNullEmptyOrWhitespaceSchema(String input) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> validator.validateSchema(input)
        );

        assertEquals("Invalid JSON Schema", exception.getMessage());
    }
}
