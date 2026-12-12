package fr.formation.musicstore.repository;

import java.nio.file.Path;
import fr.formation.musicstore.MusicstoreApplication;
import fr.formation.musicstore.dto.*;
import fr.formation.musicstore.entity.Role;
import fr.formation.musicstore.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationRestartTests {
    @TempDir private Path directory;

    @Test
    void accountsPasswordsAndTokensSurviveRestartWithTheSameSigningKey() {
        TokenDTO registered;
        try (var app = start()) {
            registered = app.getBean(AuthService.class).inscrire(new InscriptionDTO(
                    new ClientDTO(null, "Nom", "Prenom", "durable@example.com", null), "Durable-password-123"));
        }
        try (var app = start()) {
            var loggedIn = app.getBean(AuthService.class).connecter(new ConnexionDTO("DURABLE@EXAMPLE.COM", "Durable-password-123"));
            assertThat(loggedIn.clientId()).isEqualTo(registered.clientId());
            assertThat(loggedIn.role()).isEqualTo(Role.CLIENT);
            assertThat(app.getBean(JwtDecoder.class).decode(registered.accessToken()).getClaimAsString("sub")).isNotBlank();
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(MusicstoreApplication.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + directory.resolve("auth").toString().replace('\\', '/'),
                        "--spring.profiles.active=restart-check", "--spring.jpa.hibernate.ddl-auto=update",
                        "--musicstore.jwt.secret=durable-test-only-secret-with-at-least-32-bytes",
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }
}
