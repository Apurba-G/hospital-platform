// src/main/java/com/hospital/crud/config/KafkaTopicConfig.java
package com.hospital.crud.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${kafka.topics.employee-events.partitions:3}")
    private int employeeEventsPartitions;

    @Value("${kafka.topics.employee-events.replicas:1}")
    private int employeeEventsReplicas;

    @Value("${kafka.topics.user-events.partitions:3}")
    private int userEventsPartitions;

    @Value("${kafka.topics.user-events.replicas:1}")
    private int userEventsReplicas;

    @Bean
    public NewTopic employeeEventsTopic() {
        return TopicBuilder.name("employee-events")
                .partitions(employeeEventsPartitions)
                .replicas(employeeEventsReplicas)
                .build();
    }

    @Bean
    public NewTopic userEventsTopic() {
        return TopicBuilder.name("user-events")
                .partitions(userEventsPartitions)
                .replicas(userEventsReplicas)
                .build();
    }
}