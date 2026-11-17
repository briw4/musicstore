package fr.formation.musicstore.config;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
public class JwtConfiguration {
    @Bean
    public SecretKey jwtKey(@Value("${musicstore.jwt.secret:}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (secret.isEmpty()) {
            bytes = new byte[48];
            new SecureRandom().nextBytes(bytes);
        } else if (bytes.length < 32) {
            throw new IllegalArgumentException("MUSICSTORE_JWT_SECRET doit contenir au moins 32 octets");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtKey) {
        var decoder = NimbusJwtDecoder.withSecretKey(jwtKey).macAlgorithm(MacAlgorithm.HS256).build();
        var audience = new JwtClaimValidator<List<String>>("aud", values -> values != null && values.contains("musicstore-api"));
        var expiration = new JwtClaimValidator<Object>("exp", value -> value != null);
        var subject = new JwtClaimValidator<String>("sub", value -> value != null && value.matches("[1-9][0-9]*"));
        var client = new JwtClaimValidator<Object>("clientId", value -> value instanceof Number number && number.longValue() > 0);
        var roles = new JwtClaimValidator<Object>("roles", value -> value instanceof List<?> list && !list.isEmpty()
                && list.stream().allMatch(role -> "CLIENT".equals(role) || "ADMIN".equals(role)));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer("musicstore"),
                audience, expiration, subject, client, roles));
        return decoder;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}
