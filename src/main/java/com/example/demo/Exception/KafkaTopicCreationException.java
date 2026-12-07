package com.example.demo.Exception;

public class KafkaTopicCreationException extends RuntimeException 
{
    public KafkaTopicCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}
