package edu.sumdu.web;

import edu.sumdu.core.Book;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    @Value("${mail.resend.api-key}") private String key;
    @Value("${mail.resend.from}") private String apiFrom;
    private final JavaMailSender sender;
    private final EmailTemplateProcessor templates;
    @Value("${catalog.mail.from}") private String from;
    @Value("${catalog.mail.to}") private String to;

    public MailService(JavaMailSender sender, EmailTemplateProcessor templates) {
        this.sender = sender;
        this.templates = templates;
    }

    public void sendNewBookEmail(Book book) {
        var html = templates.process("new_book.ftl", Map.of(
                "title", book.title(), "author", book.author(), "year", Integer.toString(book.year()),
                "added", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        send(to, "Нова книга в каталозі", html);
    }

    public boolean send(String recipient, String subject, String html) {
        if (recipient.isBlank()) {
            log.info("Mail disabled: no recipient configured");
            return false;
        }
        try {
            if (!key.isBlank()) {
                org.springframework.web.client.RestClient.create().post()
                        .uri("https://api.resend.com/emails")
                        .headers(h -> h.setBearerAuth(key))
                        .body(Map.of("from", apiFrom, "to", java.util.List.of(recipient),
                                "subject", subject, "html", html))
                        .retrieve().toBodilessEntity();
                return true;
            }
            var message = sender.createMimeMessage();
            var helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(from);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(html, true);
            sender.send(message);
            log.info("SMTP accepted HTML notification");
            return true;
        } catch (Exception e) {
            log.warn("Mail failed: {}", e.getClass().getSimpleName());
            return false;
        }
    }
}
