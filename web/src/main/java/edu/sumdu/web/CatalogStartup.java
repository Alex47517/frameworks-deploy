package edu.sumdu.web;

import edu.sumdu.core.CatalogService;
import edu.sumdu.core.PageRequest;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CatalogStartup implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(CatalogStartup.class);

    @Autowired
    private CatalogService service;

    @Value("${spring.application.name}")
    private String name;

    @Value("${catalog.page-size}")
    private int size;

    @Override
    public void run(ApplicationArguments args) {
        var page = service.search("", new PageRequest(1, size, "title"));
        log.info("{} | books={} | page-size={}", name, page.total(), size);
    }

    @PreDestroy
    public void stop() {
        log.info("{} stopped", name);
    }
}
