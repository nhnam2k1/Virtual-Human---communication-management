package com.example.demo.Service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.Entity.TopicSchema;
import com.example.demo.Exception.DuplicateTopic;
import com.example.demo.Exception.TopicNotFoundException;
import com.example.demo.Repository.TopicSchemaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TopicService {
    private final KafkaService kafkaService;
    private final TopicSchemaRepository topicSchemaRepository;

    public TopicSchema getTopicByName(String name) {
        var option = topicSchemaRepository.findByName(name);
        if (option.isEmpty()){
            throw new TopicNotFoundException(name + " is not avaialble");
        }
        return option.get();
    }

    public TopicSchema createTopic(TopicSchema topic)  {
        String topicName = topic.getName();
        Optional<TopicSchema> optTopic = topicSchemaRepository.findByName(topicName);

        if (optTopic.isPresent()) {
            throw new DuplicateTopic("Topic already exists");
        }

        // Create Kafka topic
        kafkaService.createTopic(topicName);

        // Save to DB
        return topicSchemaRepository.save(topic);
    }
}