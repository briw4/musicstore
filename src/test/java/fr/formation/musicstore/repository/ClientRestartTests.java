package fr.formation.musicstore.repository;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import fr.formation.musicstore.MusicstoreApplication;
import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.service.PanierService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class ClientRestartTests {

    @TempDir
    private Path directory;

    @Test
    void clientsAndChangedEmailLookupsSurviveApplicationRestarts() {
        String databaseUrl = "jdbc:h2:file:" + directory.resolve("clients").toString().replace(File.separatorChar, '/');
        Client created;
        Client updated;
        try (var application = start(databaseUrl)) {
            created = application.getBean(ClientRepository.class).create(new Client(999L,
                    "Dupont", "Jean", "JEAN.DUPONT@EXAMPLE.COM", null));
        }
        assertThat(Files.isRegularFile(directory.resolve("clients.mv.db"))).isTrue();

        try (var application = start(databaseUrl)) {
            var repository = application.getBean(ClientRepository.class);
            assertThat(repository.findById(created.getId())).contains(created);
            assertThat(repository.findByEmail("JEAN.DUPONT@EXAMPLE.COM")).contains(created);
            updated = repository.update(created.getId(), created.withEmail("new@example.com")
                    .withTelephone("0700000000")).orElseThrow();
        }

        try (var application = start(databaseUrl)) {
            var repository = application.getBean(ClientRepository.class);
            assertThat(repository.findById(created.getId())).contains(updated);
            assertThat(repository.findByEmail("jean.dupont@example.com")).isEmpty();
            assertThat(repository.findByEmail("NEW@EXAMPLE.COM")).contains(updated);
            assertThat(repository.create(created.withEmail("second@example.com")).getId()).isGreaterThan(created.getId());
            assertThat(application.getBean(PanierService.class).creer(created.getId()).clientId()).isEqualTo(created.getId());
        }
    }

    private ConfigurableApplicationContext start(String databaseUrl) {
        return new SpringApplicationBuilder(MusicstoreApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.datasource.url=" + databaseUrl, "--spring.jpa.hibernate.ddl-auto=update",
                        "--spring.profiles.active=restart-check", "--spring.main.banner-mode=off",
                        "--logging.level.root=WARN");
    }
}
