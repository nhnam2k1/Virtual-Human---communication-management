package com.example.demo.DTO;

import java.util.Map;

import com.example.demo.Annotation.ValidSchemaMap;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TopicRequest{
 
    @Size(max = 249)
    @NotBlank(message = "Topic name must not be blank")
    private String name;
    
    @ValidSchemaMap
    @NotNull(message = "Schema must not be null")
    private Map<String, Object> schema;
}