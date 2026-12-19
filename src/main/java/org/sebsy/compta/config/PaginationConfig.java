package org.sebsy.compta.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode;
import org.springframework.data.web.config.SpringDataWebSettings;

/**
 * Applique spring.data.web.pageable.serialization-mode (application.yaml).
 * Spring Data REST déclare son propre PageableHandlerMethodArgumentResolver : DataWebAutoConfiguration,
 * qui lit normalement cette propriété, se désactive alors. Ce bean fait ce qu'elle aurait fait.
 */
@Configuration
public class PaginationConfig {

    @Bean
    SpringDataWebSettings springDataWebSettings(
            @Value("${spring.data.web.pageable.serialization-mode:direct}") PageSerializationMode mode) {
        return new SpringDataWebSettings(mode);
    }
}
