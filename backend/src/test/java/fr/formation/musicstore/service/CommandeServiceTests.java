package fr.formation.musicstore.service;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.exception.BusinessException;
import fr.formation.musicstore.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:orders-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
class CommandeServiceTests {
    @Autowired private CommandeService service;
    @Autowired private CommandeQueryService queries;
    @Autowired private PanierService paniers;
    @Autowired private ClientRepository clients;
    @Autowired private SpringDataClientRepository clientRows;
    @Autowired private InstrumentRepository instruments;
    @Autowired private CommandeRepository commandes;
    private Long panierId;
    private Long clientId;
    private Instrument instrument;

    @BeforeEach
    void prepare() {
        commandes.deleteAll();
        clientRows.deleteAll();
        instruments.findAll().forEach(item -> instruments.deleteById(item.getId()));
        clientId = clients.create(new Client(null, "Dupont", "Jean", "order@example.com", null)).getId();
        instrument = instruments.create(new Instrument(null, "Guitare", "Fender", TypeInstrument.GUITARE,
                new BigDecimal("10.10"), 3, null));
        panierId = paniers.creer(clientId).id();
    }

    @Test
    void checkoutRepricesDecrementsStockAndKeepsAnIndependentOrderSnapshot() {
        paniers.ajouterInstrument(panierId, instrument.getId(), 2);
        instruments.update(instrument.getId(), instrument.withPrix(new BigDecimal("12.25")));
        var created = service.creer(panierId);

        assertThat(created.montant()).isEqualByComparingTo("24.50");
        assertThat(created.statut()).isEqualTo(StatutCommande.VALIDEE);
        assertThat(instruments.findById(instrument.getId()).orElseThrow().getQuantiteStock()).isEqualTo(1);
        assertThat(paniers.consulter(panierId).articles()).isEmpty();
        instruments.deleteById(instrument.getId());
        assertThat(queries.consulter(created.id())).isEqualTo(created);
        assertThat(queries.historiqueClient(clientId)).containsExactly(created);
        assertThat(queries.historique()).containsExactly(created);
    }

    @Test
    void emptyOrdersAreRejectedWithoutPersistingAnything() {
        assertThatThrownBy(() -> service.creer(panierId)).isInstanceOf(BusinessException.class);
        assertThat(commandes.count()).isZero();
        assertThat(instruments.findById(instrument.getId())).contains(instrument);
    }

    @Test
    void aLateStockFailureRollsBackEarlierStockChangesAndPreservesTheCart() {
        var second = instruments.create(instrument.withNom("Piano"));
        paniers.ajouterInstrument(panierId, instrument.getId(), 2);
        var before = paniers.ajouterInstrument(panierId, second.getId(), 2);
        instruments.update(second.getId(), second.withQuantiteStock(0));

        assertThatThrownBy(() -> service.creer(panierId)).isInstanceOf(BusinessException.class);
        assertThat(commandes.count()).isZero();
        assertThat(instruments.findById(instrument.getId())).contains(instrument);
        assertThat(paniers.consulter(panierId)).isEqualTo(before);
    }

    @Test
    void competingCartsCannotOversellTheSameStock() throws Exception {
        Long secondCart = paniers.creer(clientId).id();
        paniers.ajouterInstrument(panierId, instrument.getId(), 2);
        paniers.ajouterInstrument(secondCart, instrument.getId(), 2);
        var ids = java.util.List.of(panierId, secondCart);
        var start = new CountDownLatch(1);
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var results = IntStream.range(0, 2).mapToObj(i -> executor.submit(() -> {
                start.await();
                try {
                    service.creer(ids.get(i));
                    return true;
                } catch (BusinessException | ObjectOptimisticLockingFailureException exception) {
                    return false;
                }
            })).toList();
            start.countDown();
            int accepted = 0;
            for (var result : results) {
                if (result.get()) accepted++;
            }
            assertThat(accepted).isEqualTo(1);
        }
        assertThat(commandes.count()).isEqualTo(1);
        assertThat(instruments.findById(instrument.getId()).orElseThrow().getQuantiteStock()).isEqualTo(1);
        assertThat(paniers.consulter(panierId).articles().size()
                + paniers.consulter(secondCart).articles().size()).isEqualTo(1);
    }

    @Test
    void statusTransitionsAreForwardOnlyAndDoNotDeductStockTwice() {
        paniers.ajouterInstrument(panierId, instrument.getId(), 1);
        var created = service.creer(panierId);
        assertThatThrownBy(() -> queries.modifierStatut(created.id(), StatutCommande.LIVREE))
                .isInstanceOf(BusinessException.class);
        assertThat(queries.modifierStatut(created.id(), StatutCommande.EXPEDIEE).statut())
                .isEqualTo(StatutCommande.EXPEDIEE);
        assertThat(queries.modifierStatut(created.id(), StatutCommande.LIVREE).statut())
                .isEqualTo(StatutCommande.LIVREE);
        assertThatThrownBy(() -> queries.modifierStatut(created.id(), StatutCommande.VALIDEE))
                .isInstanceOf(BusinessException.class);
        assertThat(instruments.findById(instrument.getId()).orElseThrow().getQuantiteStock()).isEqualTo(2);
        assertThatThrownBy(() -> service.creer(panierId)).isInstanceOf(BusinessException.class);
        assertThat(commandes.count()).isEqualTo(1);
    }
}
