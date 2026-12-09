package com.btfd.payment;


import com.btfd.common.WebSecurity;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        WebSecurity.stateless(http);
        return http.authorizeHttpRequests(a->a.requestMatchers("/internal/**","/simulator/**","/actuator/health").permitAll().anyRequest().denyAll()).build();
    }
}
