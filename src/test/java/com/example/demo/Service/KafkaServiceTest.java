package com.example.demo.Service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.ExecutionException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.CreateTopicsResult;
import org.apache.kafka.common.KafkaFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.Exception.KafkaTopicCreationException;

@ExtendWith(MockitoExtension.class)
class KafkaServiceTest {
    @Mock
    private AdminClient adminClient;

    @InjectMocks
    private KafkaService kafkaService;

    @Test
    void createTopic_successful() throws Exception {
        String topicName = "test-topic";

        CreateTopicsResult resultMock = mock(CreateTopicsResult.class);
        KafkaFuture<Void> futureMock = mock(KafkaFuture.class);

        when(adminClient.createTopics(anyCollection())).thenReturn(resultMock);
        when(resultMock.all()).thenReturn(futureMock);
        when(futureMock.get()).thenReturn(null); // Simulate success

        assertDoesNotThrow(() -> kafkaService.createTopic(topicName));

        verify(adminClient).createTopics(argThat(topics ->
            topics.stream().anyMatch(topic -> topic.name().equals(topicName))
        ));
    }

    @Test
    void createTopic_kafkaFails_throwsException() throws Exception {
        String topicName = "fail-topic";

        CreateTopicsResult resultMock = mock(CreateTopicsResult.class);
        KafkaFuture<Void> futureMock = mock(KafkaFuture.class);

        when(adminClient.createTopics(anyCollection())).thenReturn(resultMock);
        when(resultMock.all()).thenReturn(futureMock);
        when(futureMock.get()).thenThrow(new ExecutionException(new RuntimeException("Kafka error")));

        KafkaTopicCreationException ex = assertThrows(
            KafkaTopicCreationException.class,
            () -> kafkaService.createTopic(topicName)
        );

        assertTrue(ex.getMessage().contains("Kafka topic creation failed"));
        verify(adminClient).createTopics(anyCollection());
    }

    @Test
    void testCreateTopic_InterruptedException() throws Exception {
        // Given
        String topicName = "test-topic";
        CreateTopicsResult mockResult = mock(CreateTopicsResult.class);
        KafkaFuture<Void> kafkaFuture = mock(KafkaFuture.class);

        when(adminClient.createTopics(anyList())).thenReturn(mockResult);
        when(mockResult.all()).thenReturn(kafkaFuture);
        when(kafkaFuture.get()).thenThrow(new InterruptedException("Thread interrupted"));

        // When / Then
        KafkaTopicCreationException exception = assertThrows(
            KafkaTopicCreationException.class,
            () -> kafkaService.createTopic(topicName)
        );

        assertTrue(exception.getMessage().contains("Kafka topic creation failed"));
        verify(adminClient).createTopics(anyList());
    }
}
