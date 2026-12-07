package com.example.demo.Validator;

import org.apache.avro.Schema;
import org.apache.avro.SchemaParseException;
import org.springframework.stereotype.Component;

@Component
public class AvroSchemaValidator {
    public void validate(String avroSchemaJson) {
        try {
            new Schema.Parser().parse(avroSchemaJson);
        } 
        catch (SchemaParseException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid Avro schema: " + e.getMessage(), e);
        }
    }
}