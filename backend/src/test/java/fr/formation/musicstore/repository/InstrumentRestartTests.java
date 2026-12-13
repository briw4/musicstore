package fr.formation.musicstore.repository;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import fr.formation.musicstore.MusicstoreApplication;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class InstrumentRestartTests {

    @TempDir
    private Path directory;

    @Test
    void committedCreatesUpdatesAndDeletesSurviveApplicationRestarts() {
        String databaseUrl = "jdbc:h2:file:" + directory.resolve("catalog").toString().replace(File.separatorChar, '/');
        Instrument created;
        Instrument updated;
        try (var application = start(databaseUrl)) {
            created = application.getBean(InstrumentRepository.class).create(new Instrument(999L,
                    "Fender Stratocaster", "Fender", TypeInstrument.GUITARE, new BigDecimal("1299.00"),
                    3, "Modele de demonstration"));
        }
        assertThat(Files.isRegularFile(directory.resolve("catalog.mv.db"))).isTrue();

        try (var application = start(databaseUrl)) {
            var repository = application.getBean(InstrumentRepository.class);
            assertThat(repository.findById(created.getId())).contains(created);
            assertThat(repository.findByMarque("FENDER")).containsExactly(created);
            assertThat(repository.findByType(TypeInstrument.GUITARE)).containsExactly(created);
            assertThat(repository.findByPrixGreaterThan(new BigDecimal("1298.99"))).containsExactly(created);
            assertThat(repository.findByQuantiteStockLessThan(5)).containsExactly(created);
            updated = repository.update(created.getId(), created.withPrix(new BigDecimal("1399.50"))
                    .withQuantiteStock(2)).orElseThrow();
        }

        try (var application = start(databaseUrl)) {
            var repository = application.getBean(InstrumentRepository.class);
            assertThat(repository.findById(created.getId())).contains(updated);
            assertThat(repository.deleteById(created.getId())).isTrue();
        }

        try (var application = start(databaseUrl)) {
            var repository = application.getBean(InstrumentRepository.class);
            assertThat(repository.findById(created.getId())).isEmpty();
            assertThat(repository.findByMarque("Fender")).isEmpty();
            assertThat(repository.create(created).getId()).isGreaterThan(created.getId());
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
