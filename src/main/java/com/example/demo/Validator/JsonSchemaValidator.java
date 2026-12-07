package com.example.demo.Validator;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;

@Component
public class JsonSchemaValidator {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void validateSchema(String schemaJson)   {
        if (schemaJson == null || schemaJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid JSON Schema");
        }
        
        try {
            JsonNode schemaNode;
            schemaNode = objectMapper.readTree(schemaJson);
            // Use the appropriate version (you can choose V201909, V202012, etc.)
            JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            // Just validate the schema structure itself
            factory.getSchema(schemaNode);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid JSON Schema");
        }
    }
}
