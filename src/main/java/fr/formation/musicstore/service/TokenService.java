package fr.formation.musicstore.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import fr.formation.musicstore.dto.TokenDTO;
import fr.formation.musicstore.entity.CompteUtilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class TokenService {
    private final JwtEncoder encoder;
    private final Duration ttl;

    public TokenService(JwtEncoder encoder, @Value("${musicstore.jwt.ttl:PT30M}") String ttl) {
        this.encoder = encoder;
        this.ttl = Duration.parse(ttl);
        if (this.ttl.getSeconds() < 1 || this.ttl.compareTo(Duration.ofDays(1)) > 0) {
            throw new IllegalArgumentException("La duree JWT doit etre comprise entre 1 seconde et 24 heures");
        }
    }

    public TokenDTO creer(CompteUtilisateur compte) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("musicstore").audience(List.of("musicstore-api"))
                .subject(compte.getId().toString()).issuedAt(now).expiresAt(now.plus(ttl))
                .claim("clientId", compte.getClient().getId()).claim("roles", List.of(compte.getRole().name())).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenDTO(token, "Bearer", ttl.toSeconds(), compte.getClient().getId(), compte.getRole());
    }
}
