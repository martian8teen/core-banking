package com.btfd.common;


import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.core.*;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
public final class JwtSupport {
    private JwtSupport() {}
    public static final String ISSUER="btfd-user-demo";
    public static final String AUDIENCE="btfd-core";
    private static SecretKeySpec key(String secret) {
        byte[] bytes=secret.getBytes(StandardCharsets.UTF_8);
        if(bytes.length<32) throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    public static JwtDecoder decoder(String secret) {
        var decoder=NimbusJwtDecoder.withSecretKey(key(secret)).macAlgorithm(MacAlgorithm.HS256).build();
        OAuth2TokenValidator<Jwt> audience=jwt -> jwt.getAudience()!=null && jwt.getAudience().contains(AUDIENCE)
            ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Wrong audience",null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(ISSUER),audience));
        return decoder;
    }
    public static String issue(String secret,String userId,String role,String branch) {
        var now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer(ISSUER).subject(userId).audience(List.of(AUDIENCE)).issuedAt(now).expiresAt(now.plusSeconds(1800))
            .claim("role",role).claim("branch",branch).build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(key(secret))).encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
    }
}
