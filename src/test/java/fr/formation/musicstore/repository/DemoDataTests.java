package fr.formation.musicstore.repository;

import java.nio.file.Path;
import fr.formation.musicstore.MusicstoreApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;

class DemoDataTests {
    @TempDir private Path directory;

    @Test
    void initialDataIsPersistentAndDoesNotDuplicateOrDeductStockAgain() {
        java.util.List<fr.formation.musicstore.entity.Instrument> catalogue;
        try (var app = start()) {
            catalogue = app.getBean(InstrumentRepository.class).findAll();
            assertThat(catalogue).hasSize(10);
            assertThat(app.getBean(ClientRepository.class).findAll()).hasSize(5);
            assertThat(app.getBean(CommandeRepository.class).count()).isEqualTo(2);
            assertThat(catalogue.stream().mapToInt(item -> item.getQuantiteStock()).sum()).isEqualTo(242);
            assertThat(catalogue).filteredOn(item -> item.getQuantiteStock() < 5).hasSizeGreaterThanOrEqualTo(3);
            assertThat(catalogue).filteredOn(item -> item.getQuantiteStock() == 0).isNotEmpty();
        }
        try (var app = start()) {
            assertThat(app.getBean(InstrumentRepository.class).findAll()).isEqualTo(catalogue);
            assertThat(app.getBean(ClientRepository.class).findAll()).hasSize(5);
            assertThat(app.getBean(CommandeRepository.class).count()).isEqualTo(2);
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(MusicstoreApplication.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + directory.resolve("demo").toString().replace('\\', '/'),
                        "--spring.profiles.active=demo", "--spring.jpa.hibernate.ddl-auto=update",
                        "--musicstore.admin.email=", "--musicstore.admin.password=",
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }
}
