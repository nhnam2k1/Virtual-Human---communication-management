package com.example.demo.Repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.demo.Entity.TopicSchema;

@DataJpaTest
class TopicSchemaRepositoryTest {
    @Autowired
    private TopicSchemaRepository topicSchemaRepository;

    @Test
    void whenFindByName_thenReturnTopicSchema() {
        // Arrange
        Map<String, Object> schemaMap = Map.of(
            "type", "record",
            "name", "TestRecord",
            "fields", List.of(
                Map.of("name", "field1", "type", "string"),
                Map.of("name", "field2", "type", "int")
            )
        );
        String topicName = "test-topic";
        TopicSchema topic = new TopicSchema();
        topic.setName(topicName);
        topic.setSchema(schemaMap);
        topicSchemaRepository.save(topic);

        // Act
        Optional<TopicSchema> found = topicSchemaRepository.findByName(topicName);

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo(topicName);
    }

    @Test
    void whenFindByName_notFound_thenReturnEmpty() {
        Optional<TopicSchema> found = topicSchemaRepository.findByName("non-existent");
        assertThat(found).isEmpty();
    }
}
