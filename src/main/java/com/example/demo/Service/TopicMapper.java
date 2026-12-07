package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.demo.DTO.TopicRequest;
import com.example.demo.DTO.TopicResponse;
import com.example.demo.Entity.TopicSchema;

@Service
public class TopicMapper 
{
    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;
    
    public TopicSchema toEntity(TopicRequest topicRequest) {
        if (topicRequest == null) return null;
        
        TopicSchema topic = new TopicSchema();
        topic.setName(topicRequest.getName());
        topic.setSchema(topicRequest.getSchema());
        return topic;
    }

    public TopicRequest toDto(TopicSchema topic) {
        if (topic == null) return null;
        
        TopicRequest topicRequest = new TopicRequest();
        topicRequest.setName(topic.getName());
        topicRequest.setSchema(topic.getSchema());
        return topicRequest;
    }

    public TopicResponse toResponse(TopicSchema topic) {
        if (topic == null) return null;
        
        return new TopicResponse(
            topic.getName(),
            topic.getSchema(),
            bootstrapServers
        );
    }
}
