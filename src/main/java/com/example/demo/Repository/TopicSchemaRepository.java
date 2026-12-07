package com.example.demo.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.Entity.TopicSchema;

@Repository
public interface TopicSchemaRepository extends JpaRepository<TopicSchema, UUID> {
    Optional<TopicSchema> findByName(String name);
}
