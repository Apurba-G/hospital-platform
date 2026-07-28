package com.hospital.auth;

import com.hospital.auth.event.consumer.EmployeeEventConsumer;
import com.hospital.auth.event.publisher.OutboxRelay;
import com.hospital.auth.event.publisher.UserEventPublisher;
import com.hospital.auth.service.TokenRevocationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AuthServiceApplicationTests {

    @MockBean
    private StringRedisTemplate redisTemplate;

    @MockBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private UserEventPublisher userEventPublisher;

    @MockBean
    private TokenRevocationService tokenRevocationService;

    @MockBean
    private OutboxRelay outboxRelay;

    @MockBean
    private EmployeeEventConsumer employeeEventConsumer;

    @MockBean
    private ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory;

    @Test
    void contextLoads() {
        // Verifies Spring context initialization in test profile
    }
}