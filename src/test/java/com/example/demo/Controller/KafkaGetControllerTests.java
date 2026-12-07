package com.example.demo.Controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.DTO.TopicResponse;
import com.example.demo.Entity.TopicSchema;
import com.example.demo.Exception.TopicNotFoundException;
import com.example.demo.Service.TopicMapper;
import com.example.demo.Service.TopicService;

@WebMvcTest(KafkaController.class)
class KafkaGetControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TopicService topicService;

    @MockitoBean
    private TopicMapper topicMapper;

    @Test
    void getTopicByName_missingNameParam_shouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/topics")) // no `name` param
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTopicByName_topicNotFound_returnsNotFound() throws Exception {
        when(topicService.getTopicByName("unknown"))
        .thenThrow(new TopicNotFoundException("Not found"));

        mockMvc.perform(get("/topics")
                        .param("name", "unknown"))
            .andExpect(status().isNotFound());
    }

    @Test
    void getTopicByName_nameBlank_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/topics")
                        .param("name", " "))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0]").exists());
    }

    @Test
    void getTopicByName_nameMissing_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/topics"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void getTopicByName_shouldReturnTopicResponse() throws Exception {
        String topicName = "test-topic";
        TopicSchema schema = new TopicSchema();
        schema.setId(UUID.randomUUID());
        schema.setName(topicName);
        schema.setSchema(Map.of("field", "value"));

        TopicResponse response = new TopicResponse(topicName, 
                                Map.of("field", "value"), 
                                "localhost:9092");

        Mockito.when(topicService.getTopicByName(topicName))
                .thenReturn(schema);
        Mockito.when(topicMapper.toResponse(schema))
                .thenReturn(response);

        mockMvc.perform(get("/topics")
                        .param("name", topicName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(topicName))
                .andExpect(jsonPath("$.schema.field").value("value"))
                .andExpect(jsonPath("$.bootstrapServers").value("localhost:9092"));
    }
}
