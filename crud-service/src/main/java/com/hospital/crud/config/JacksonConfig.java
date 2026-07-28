// src/main/java/com/hospital/crud/config/JacksonConfig.java
package com.hospital.crud.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                // Dates as ISO strings, not epoch numbers
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                // Ignore unknown fields — forward-compatible with new event versions
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                // Don't fail if auth-service adds new enum values we don't know yet
                .enable(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL);
    }
}