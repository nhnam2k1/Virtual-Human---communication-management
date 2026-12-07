package com.example.demo.Entity;

import java.util.Map;
import java.util.UUID;

import com.example.demo.Converter.JsonConverter;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "topics")
public class TopicSchema {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "schemaJson",columnDefinition = "TEXT")
    @Convert(converter = JsonConverter.class)
    private Map<String, Object> schema;
}
