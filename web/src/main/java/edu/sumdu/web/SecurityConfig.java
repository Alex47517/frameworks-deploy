package edu.sumdu.web;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.http.HttpMethod;
import org.slf4j.*;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain security(HttpSecurity http) throws Exception {
        var login = new LoginUrlAuthenticationEntryPoint("/login");
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/actuator/health", "/login", "/register", "/confirm", "/error", "/403", "/404",
                        "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/api/**", "/books/add", "/books/*/edit").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/", "/books", "/books/*", "/comments",
                        "/users/*/comments").hasAnyRole("USER", "ADMIN")
                .anyRequest().hasRole("ADMIN"))
            .formLogin(f -> f.loginPage("/login").successHandler((req, res, auth) -> {
                log.info("Login: {}", auth.getName());
                res.sendRedirect("/books");
            }).permitAll())
            .logout(l -> l.addLogoutHandler((req, res, auth) -> {
                if (auth != null) log.info("Logout: {}", auth.getName());
            }).logoutSuccessUrl("/login?logout"))
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> {
                if (req.getRequestURI().startsWith("/api/")) res.setStatus(401);
                else login.commence(req, res, ex);
            }).accessDeniedHandler((req, res, ex) -> {
                res.setStatus(403);
                if (!req.getRequestURI().startsWith("/api/"))
                    req.getRequestDispatcher("/403").forward(req, res);
            }));
        return http.build();
    }
}
