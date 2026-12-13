package edu.sumdu.core;

import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class AccountDetailsService implements UserDetailsService {
    private final UserPort users;
    private final PasswordEncoder encoder;

    public AccountDetailsService(UserPort users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String name) {
        var u = users.byName(name).orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
        return org.springframework.security.core.userdetails.User.withUsername(u.username())
                .password(u.password()).roles(u.role()).disabled(!u.enabled()).build();
    }

    public String register(String name, String password, boolean confirmation) {
        if ("admin".equalsIgnoreCase(name) || !name.matches("[a-zA-Z0-9_.-]{3,40}") || password.length() < 8 ||
                password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72 ||
                users.byName(name).isPresent()) throw new IllegalArgumentException();
        String code = confirmation ? UUID.randomUUID().toString() : null;
        users.register(name, encoder.encode(password), code);
        return code;
    }

    public boolean confirm(String code) { return users.confirm(code); }
}
