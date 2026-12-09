package com.btfd.gateway;

import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
public class GatewaySecurity {
    @Bean ReactiveJwtDecoder decoder(@Value("${app.jwt-secret}") String secret){
        var key=new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256");
        var decoder=NimbusReactiveJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> audience=jwt->jwt.getAudience()!=null&&jwt.getAudience().contains("btfd-core")?OAuth2TokenValidatorResult.success():OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Wrong audience",null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer("btfd-user-demo"),audience));
        return decoder;
    }
    @Bean SecurityWebFilterChain chain(ServerHttpSecurity http){
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
            .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
            .authorizeExchange(a->a.pathMatchers(HttpMethod.OPTIONS,"/**").permitAll()
                .pathMatchers("/api/auth/login","/actuator/health","/simulator/**").permitAll()
                .pathMatchers("/api/**").authenticated().anyExchange().denyAll())
            .oauth2ResourceServer(o->o.jwt(org.springframework.security.config.Customizer.withDefaults())).build();
    }
}
