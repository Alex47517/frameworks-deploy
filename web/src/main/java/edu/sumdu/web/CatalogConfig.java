package edu.sumdu.web;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogConfig {
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
