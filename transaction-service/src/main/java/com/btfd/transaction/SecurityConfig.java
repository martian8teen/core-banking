package com.btfd.transaction;


import com.btfd.common.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
    @Bean JwtDecoder decoder(@Value("${app.jwt-secret}") String secret){return JwtSupport.decoder(secret);}
    @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
        WebSecurity.stateless(http);
        return http.cors(c->c.configurationSource(WebSecurity.localCors()))
            .authorizeHttpRequests(a->a.requestMatchers("/internal/payments/**","/actuator/health").permitAll().requestMatchers("/api/**").authenticated().anyRequest().denyAll())
            .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(WebSecurity.roles()))).build();
    }
}
