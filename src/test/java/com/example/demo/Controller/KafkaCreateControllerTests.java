package com.example.demo.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.DTO.TopicRequest;
import com.example.demo.DTO.TopicResponse;
import com.example.demo.Entity.TopicSchema;
import com.example.demo.Service.TopicMapper;
import com.example.demo.Service.TopicService;
import com.example.demo.Validator.AvroSchemaValidator;
import com.example.demo.Validator.JsonSchemaValidator;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(KafkaController.class)
class KafkaCreateControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TopicService topicService;

    @MockitoBean
    private TopicMapper topicMapper;

    @MockitoBean
    private JsonSchemaValidator jsonSchemaValidator;

    @MockitoBean
    private AvroSchemaValidator avroSchemaValidator;

    @ParameterizedTest
    @MethodSource("invalidTopicRequests")
    void createTopic_invalidPayload_shouldReturnBadRequest(String jsonPayload) throws Exception {
        mockMvc.perform(post("/topics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    void createTopic_shouldReturnTopicResponse() throws Exception {
        TopicRequest request = new TopicRequest();
        request.setName("new-topic");
        request.setSchema(Map.of("foo", "bar"));

        TopicSchema entity = new TopicSchema();
        entity.setId(UUID.randomUUID());
        entity.setName("new-topic");
        entity.setSchema(Map.of("foo", "bar"));

        TopicResponse response = new TopicResponse("new-topic", 
                                Map.of("foo", "bar"), 
                                "localhost:9092");

        Mockito.when(topicMapper.toEntity(any(TopicRequest.class)))
            .thenReturn(entity);
        Mockito.when(topicService.createTopic(entity))
            .thenReturn(entity);
        Mockito.when(topicMapper.toResponse(entity))
            .thenReturn(response);

        mockMvc.perform(post("/topics")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                            .value("new-topic"))
                .andExpect(jsonPath("$.schema.foo")
                            .value("bar"))
                .andExpect(jsonPath("$.bootstrapServers")
                            .value("localhost:9092"));
    }

    private static Stream<String> invalidTopicRequests() {
        return Stream.of(
            // Missing "name"
            """
            {
              "schema": { "key": "value" }
            }
            """,

            // Missing "schema"
            """
            {
              "name": "missing-schema"
            }
            """,

            // Blank "name"
            """
            {
              "name": " ",
              "schema": { "foo": "bar" }
            }
            """
        );
    }
}
