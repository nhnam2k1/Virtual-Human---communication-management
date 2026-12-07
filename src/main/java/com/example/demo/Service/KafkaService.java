package com.example.demo.Service;

import java.util.List;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.stereotype.Service;

import com.example.demo.Exception.KafkaTopicCreationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service 
@Slf4j
@RequiredArgsConstructor
public class KafkaService {
    private final AdminClient kafkaAdminClient;

    public void createTopic(String name) {
        log.info("Creating Kafka topic: {}", name);
        NewTopic newTopic = new NewTopic(name, 1, (short) 1);

        try {
            kafkaAdminClient.createTopics(List.of(newTopic)).all().get();
            log.info("Kafka topic created: {}", name);
        } 
        catch(InterruptedException e){
            log.error("Failed to create Kafka topic: {}", name, e);
            Thread.currentThread().interrupt();
            throw new KafkaTopicCreationException("Kafka topic creation failed: " + e.getMessage(), e);
        }
        catch (ExecutionException e) {
            log.error("Failed to create Kafka topic: {}", name, e);
            throw new KafkaTopicCreationException("Kafka topic creation failed: " + e.getMessage(), e);
        }
    }
}