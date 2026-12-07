package com.example.demo.Validator;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.demo.Annotation.ValidSchemaMap;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SchemaMapValidator implements ConstraintValidator<ValidSchemaMap, Map<String, Object>>{

    private final JsonSchemaValidator jsonSchemaValidator;
    private final AvroSchemaValidator avroSchemaValidator;
    private final ObjectMapper objectMapper;

    @Override
    public boolean isValid(Map<String, Object> schemaMap, ConstraintValidatorContext context) {
        if (schemaMap == null) return false;

        try {
            String schemaJson = objectMapper.writeValueAsString(schemaMap);

            // Detect Avro by presence of type=record
            if ("record".equals(schemaMap.get("type"))) {
                avroSchemaValidator.validate(schemaJson);
            } 
            else {
                jsonSchemaValidator.validateSchema(schemaJson);
            }

            return true;
        } catch (Exception e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Schema validation failed: " + e.getMessage())
                   .addConstraintViolation();
            return false;
        }
    }

}
