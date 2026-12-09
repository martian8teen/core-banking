package com.btfd.user;


import com.btfd.common.WebSecurity;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        WebSecurity.stateless(http);
        return http.cors(c->c.configurationSource(WebSecurity.localCors()))
            .authorizeHttpRequests(a->a.requestMatchers("/api/auth/login","/actuator/health").permitAll().anyRequest().denyAll()).build();
    }
}
