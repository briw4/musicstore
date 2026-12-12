package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.nio.file.Path;
import fr.formation.musicstore.MusicstoreApplication;
import fr.formation.musicstore.dto.CommandeDTO;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;

class CommandeRestartTests {
    @TempDir private Path directory;

    @Test
    void ordersStockAndPriceSnapshotsSurviveRestartAndCatalogueDeletion() {
        CommandeDTO created;
        Long instrumentId;
        try (var app = start()) {
            var client = app.getBean(ClientRepository.class).create(new Client(null, "Nom", "Prenom", "order@example.com", null));
            var instrument = app.getBean(InstrumentRepository.class).create(new Instrument(null, "Guitare", "Fender",
                    TypeInstrument.GUITARE, new BigDecimal("12.25"), 3, null));
            instrumentId = instrument.getId();
            var paniers = app.getBean(PanierService.class);
            var panier = paniers.creer(client.getId());
            paniers.ajouterInstrument(panier.id(), instrumentId, 2);
            created = app.getBean(CommandeService.class).creer(panier.id());
        }
        try (var app = start()) {
            assertThat(app.getBean(CommandeQueryService.class).consulter(created.id())).isEqualTo(created);
            var instruments = app.getBean(InstrumentRepository.class);
            assertThat(instruments.findById(instrumentId).orElseThrow().getQuantiteStock()).isEqualTo(1);
            instruments.deleteById(instrumentId);
        }
        try (var app = start()) {
            assertThat(app.getBean(CommandeQueryService.class).historiqueClient(created.clientId())).containsExactly(created);
        }
    }

    private ConfigurableApplicationContext start() {
        return new SpringApplicationBuilder(MusicstoreApplication.class).web(WebApplicationType.NONE)
                .run("--spring.datasource.url=jdbc:h2:file:" + directory.resolve("orders").toString().replace('\\', '/'),
                        "--spring.jpa.hibernate.ddl-auto=update", "--spring.profiles.active=restart-check",
                        "--spring.main.banner-mode=off", "--logging.level.root=WARN");
    }
}
