package edu.sumdu.web;

import org.springframework.context.annotation.*;
import edu.sumdu.core.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CommentService;
import java.time.Clock;

@Configuration
public class ServiceConfig {
    @Bean
    public CommentService commentService(CommentRepositoryPort repo, Clock clock) {
        return new CommentService(repo, clock);
    }
}
