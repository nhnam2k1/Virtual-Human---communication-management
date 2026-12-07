package com.example.demo.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.DTO.TopicRequest;
import com.example.demo.DTO.TopicResponse;
import com.example.demo.Entity.TopicSchema;
import com.example.demo.Service.TopicMapper;
import com.example.demo.Service.TopicService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/topics")
@Validated
@RequiredArgsConstructor
public class KafkaController {
    private final TopicService topicService;
    private final TopicMapper topicMapper;
    
    @GetMapping
    public ResponseEntity<TopicResponse> getTopicByName(@RequestParam(name = "name") @Size(max = 249)
                                            @NotBlank(message = "Topic name must not be blank") String name) 
    {
        TopicSchema topic = topicService.getTopicByName(name);
        TopicResponse response = topicMapper.toResponse(topic);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<TopicResponse> createTopic(@Valid @RequestBody TopicRequest request) 
    {
        TopicSchema topicSchema = topicMapper.toEntity(request);
        TopicSchema result = topicService.createTopic(topicSchema);
        TopicResponse response = topicMapper.toResponse(result);
        return ResponseEntity.ok(response);
    }
}