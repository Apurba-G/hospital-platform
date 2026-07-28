// src/main/java/com/hospital/crud/config/PageableConfig.java
package com.hospital.crud.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@Configuration
@EnableSpringDataWebSupport(
        pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO
)
public class PageableConfig {
    // Activates Pageable/Sort web argument resolvers and VIA_DTO page serialization
}