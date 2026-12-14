package se.yrgo.orderservice.client;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Component
public class ServiceTokenProvider {
    private final JwtEncoder encoder;
    private String token;
    private Instant expiresAt = Instant.EPOCH;

    public ServiceTokenProvider(@Value("${jwt.secret}") String secret) {
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    public synchronized String getToken() {
        // Gör en ny token om den gamla går ut
        if (Instant.now().isAfter(expiresAt.minus(1, ChronoUnit.MINUTES))) {
            Instant now = Instant.now();
            expiresAt = now.plus(15, ChronoUnit.MINUTES);
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .subject("orderservice")
                    .claim("role", "ORDER_SERVICE")
                    .issuedAt(now)
                    .expiresAt(expiresAt)
                    .build();
            JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
            token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        }
        return token;
    }
}
