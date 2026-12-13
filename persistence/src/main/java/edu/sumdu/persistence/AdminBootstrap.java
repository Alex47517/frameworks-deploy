package edu.sumdu.persistence;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;

@Component
public class AdminBootstrap {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Value("${APP_ADMIN_PASSWORD:}")
    private String password;

    @EventListener(ContextRefreshedEvent.class)
    @Transactional
    public void prepare() {
        if (password.isBlank()) return;
        if (password.length() < 12) throw new IllegalArgumentException("Admin password too short");
        var admin = users.findByUsername("admin").orElseGet(UserEntity::new);
        if (admin.id != null && !"ADMIN".equals(admin.role))
            throw new IllegalStateException("Reserved account name");
        admin.username = "admin";
        admin.role = "ADMIN";
        admin.enabled = true;
        if (admin.password == null || !encoder.matches(password, admin.password)) {
            admin.password = encoder.encode(password);
            users.save(admin);
        }
    }
}
