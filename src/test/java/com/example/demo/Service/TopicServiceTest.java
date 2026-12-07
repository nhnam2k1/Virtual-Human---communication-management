package com.example.demo.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.Entity.TopicSchema;
import com.example.demo.Exception.DuplicateTopic;
import com.example.demo.Exception.TopicNotFoundException;
import com.example.demo.Repository.TopicSchemaRepository;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {

    @Mock
    private KafkaService kafkaService;

    @Mock
    private TopicSchemaRepository topicSchemaRepository;

    @InjectMocks
    private TopicService topicService;

    @Test
    void getTopicByName_whenTopicExists_returnsTopic() {
        TopicSchema topic = new TopicSchema();
        topic.setName("my-topic");

        when(topicSchemaRepository.findByName("my-topic"))
                .thenReturn(Optional.of(topic));

        TopicSchema result = topicService.getTopicByName("my-topic");

        assertEquals("my-topic", result.getName());
    }

    @Test
    void getTopicByName_whenTopicMissing_throwsException() {
        when(topicSchemaRepository.findByName("missing-topic"))
                .thenReturn(Optional.empty());

        assertThrows(TopicNotFoundException.class, () -> {
            topicService.getTopicByName("missing-topic");
        });
    }

    @Test
    void createTopic_whenTopicAlreadyExists_throwsDuplicateException() {
        TopicSchema topic = new TopicSchema();
        topic.setName("existing");

        when(topicSchemaRepository.findByName("existing"))
                .thenReturn(Optional.of(topic));

        assertThrows(DuplicateTopic.class, () -> {
            topicService.createTopic(topic);
        });

        verify(kafkaService, never()).createTopic(anyString());
        verify(topicSchemaRepository, never()).save(any());
    }

    @Test
    void createTopic_whenNew_createsKafkaTopicAndSaves() {
        TopicSchema topic = new TopicSchema();
        topic.setName("new-topic");

        when(topicSchemaRepository.findByName("new-topic"))
                .thenReturn(Optional.empty());

        when(topicSchemaRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TopicSchema result = topicService.createTopic(topic);

        assertEquals("new-topic", result.getName());
        verify(kafkaService).createTopic("new-topic");
        verify(topicSchemaRepository).save(topic);
    }
}