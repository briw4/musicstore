package fr.formation.musicstore.service;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.mapper.PanierMapper;
import fr.formation.musicstore.repository.InMemoryClientRepository;
import fr.formation.musicstore.repository.InMemoryInstrumentRepository;
import fr.formation.musicstore.repository.InMemoryPanierRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PanierServiceTests {

    private final InMemoryClientRepository clients = new InMemoryClientRepository();
    private final InMemoryInstrumentRepository instruments = new InMemoryInstrumentRepository();
    private final PanierService service = new PanierService(new InMemoryPanierRepository(), clients,
            instruments, new PanierMapper(new InstrumentMapper()));
    private final Client client = clients.create(new Client(null, "Dupont", "Jean", "jean@example.com", null));
    private final Instrument instrument = instruments.create(new Instrument(null, "Guitare", "Yamaha",
            TypeInstrument.GUITARE, new BigDecimal("199.90"), 5, null));

    @Test
    void creerCreatesAnEmptyCartLinkedToTheClient() {
        var created = service.creer(client.getId());

        assertThat(created.id()).isPositive();
        assertThat(created.clientId()).isEqualTo(client.getId());
        assertThat(created.articles()).isEmpty();
        assertThat(created.montantTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(service.consulter(created.id())).isEqualTo(created);
        assertThat(service.calculerTotal(created.id())).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void creerRejectsAnUnknownClient() {
        assertThatThrownBy(() -> service.creer(Long.MAX_VALUE))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Client");
    }

    @Test
    void consulterAndCalculerTotalRejectAnUnknownCart() {
        assertThatThrownBy(() -> service.consulter(Long.MAX_VALUE))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("Panier");
        assertThatThrownBy(() -> service.calculerTotal(Long.MAX_VALUE))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void ajouterCombinesQuantitiesAndKeepsAvailableStockUnchanged() {
        var panier = service.creer(client.getId());
        var first = service.ajouterInstrument(panier.id(), instrument.getId(), 2);
        var updated = service.ajouterInstrument(panier.id(), instrument.getId(), 1);

        assertThat(updated.articles()).hasSize(1);
        assertThat(updated.articles().getFirst().instrument().id()).isEqualTo(instrument.getId());
        assertThat(updated.articles().getFirst().quantite()).isEqualTo(3);
        assertThat(updated.articles().getFirst().sousTotal()).isEqualByComparingTo("599.70");
        assertThat(service.calculerTotal(panier.id())).isEqualByComparingTo("599.70");
        assertThat(first.articles().getFirst().quantite()).isEqualTo(2);
        assertThat(instruments.findById(instrument.getId()).orElseThrow().getQuantiteStock()).isEqualTo(5);
    }
}
