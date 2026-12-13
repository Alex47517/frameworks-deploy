package edu.sumdu.web;

import freemarker.template.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import java.io.StringWriter;
import java.util.Map;

@Component
public class EmailTemplateProcessor {
    private final Configuration cfg;

    public EmailTemplateProcessor(@Qualifier("freemarkerEmailConfig") Configuration cfg) {
        this.cfg = cfg;
    }

    public String process(String name, Map<String, Object> model) {
        try {
            var writer = new StringWriter();
            cfg.getTemplate(name).process(model, writer);
            return writer.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot render " + name, e);
        }
    }
}
