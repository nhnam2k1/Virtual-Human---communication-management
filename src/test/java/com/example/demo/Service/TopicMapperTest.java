package com.example.demo.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.DTO.TopicRequest;
import com.example.demo.DTO.TopicResponse;
import com.example.demo.Entity.TopicSchema;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TopicMapperTest {
    private TopicMapper topicMapper;

    @BeforeAll
    void setup() {
        topicMapper = new TopicMapper();

        // Inject bootstrapServers value manually for testing
        ReflectionTestUtils.setField(topicMapper, 
                        "bootstrapServers", "localhost:9092");
    }

    @Test
    void toEntity_whenValidRequest_mapsCorrectly() {
        TopicRequest request = new TopicRequest();
        request.setName("test-topic");
        Map<String, Object> schema = Map.of("type", "string");
        request.setSchema(schema);

        TopicSchema entity = topicMapper.toEntity(request);

        assertNotNull(entity);
        assertEquals("test-topic", entity.getName());
        assertEquals(schema, entity.getSchema());
    }

    @Test
    void toDto_whenValidEntity_mapsCorrectly() {
        TopicSchema entity = new TopicSchema();
        entity.setName("entity-topic");
        entity.setSchema(Map.of("type", "int"));

        TopicRequest dto = topicMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals("entity-topic", dto.getName());
        assertEquals(Map.of("type", "int"), dto.getSchema());
    }

    @Test
    void toResponse_whenValidEntity_mapsCorrectly() {
        TopicSchema entity = new TopicSchema();
        entity.setName("resp-topic");
        entity.setSchema(Map.of("type", "boolean"));

        TopicResponse response = topicMapper.toResponse(entity);

        assertNotNull(response);
        assertEquals("resp-topic", response.getName());
        assertEquals(Map.of("type", "boolean"), response.getSchema());
        assertEquals("localhost:9092", response.getBootstrapServers());
    }

    @Test
    void allMappingMethods_whenNullInput_returnsNull() {
        assertNull(topicMapper.toEntity(null));
        assertNull(topicMapper.toDto(null));
        assertNull(topicMapper.toResponse(null));
    }
}
