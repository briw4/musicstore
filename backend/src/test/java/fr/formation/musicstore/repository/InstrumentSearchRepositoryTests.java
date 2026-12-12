package fr.formation.musicstore.repository;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
class InstrumentSearchRepositoryTests {

    @Autowired
    private InstrumentRepository repository;
    @Autowired
    private EntityManager entityManager;
    private Instrument first;
    private Instrument boundary;
    private Instrument piano;

    @BeforeEach
    void createCatalog() {
        first = create("Stratocaster", "Fender", TypeInstrument.GUITARE, "1299.00", 4);
        boundary = create("Telecaster", "Fender", TypeInstrument.GUITARE, "1000.00", 5);
        piano = create("Piano", "Yamaha", TypeInstrument.PIANO, "1500.00", 0);
        create("Batterie", "Roland", TypeInstrument.BATTERIE, "500.00", 10);
        entityManager.clear();
    }

    @Test
    void brandMatchingIsExactCaseInsensitiveAndOrderedById() {
        assertThat(repository.findByMarque(" fEnDeR ")).containsExactly(first, boundary);
        assertThat(repository.findByMarque("Fend")).isEmpty();
        assertThat(repository.findByMarque("Unknown")).isEmpty();
    }

    @Test
    void typeMatchingReturnsOnlyTheRequestedType() {
        assertThat(repository.findByType(TypeInstrument.GUITARE)).containsExactly(first, boundary);
        assertThat(repository.findByType(TypeInstrument.PIANO)).containsExactly(piano);
        assertThat(repository.findByType(TypeInstrument.ACCESSOIRE)).isEmpty();
    }

    @Test
    void priceThresholdIsStrictAndComparedAsADecimal() {
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1000.00"))).containsExactly(first, piano);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1000.0"))).containsExactly(first, piano);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1298.99"))).containsExactly(first, piano);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1500.00"))).isEmpty();
    }

    @Test
    void lowStockThresholdIsStrictAndIncludesOutOfStockProducts() {
        assertThat(repository.findByQuantiteStockLessThan(5)).containsExactly(first, piano);
        assertThat(repository.findByQuantiteStockLessThan(1)).containsExactly(piano);
        assertThat(repository.findByQuantiteStockLessThan(0)).isEmpty();
    }

    @Test
    void percentAndUnderscoreInABrandAreLiteralCharacters() {
        Instrument literal = create("Literal", "F%_", TypeInstrument.GUITARE, "1.00", 1);
        entityManager.clear();

        assertThat(repository.findByMarque("f%_")).containsExactly(literal);
    }

    @Test
    void zeroAndMaximumValuesRespectStrictThresholds() {
        Instrument zero = create("Zero", "Budget", TypeInstrument.ACCESSOIRE, "0.00", 0);
        Instrument cent = create("Cent", "Budget", TypeInstrument.ACCESSOIRE, "0.01", 1);
        Instrument maximum = create("Maximum", "Budget", TypeInstrument.ACCESSOIRE, "9999999999.99", Integer.MAX_VALUE);
        entityManager.clear();

        assertThat(repository.findByPrixGreaterThan(BigDecimal.ZERO)).contains(cent, maximum).doesNotContain(zero);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("0.01"))).doesNotContain(zero, cent);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("9999999999.98"))).containsExactly(maximum);
        assertThat(repository.findByQuantiteStockLessThan(Integer.MAX_VALUE)).doesNotContain(maximum);
    }

    @Test
    void searchesReflectDatabaseUpdatesAndDeletes() {
        Instrument updated = repository.update(piano.getId(), piano.withMarque("Fender")
                .withType(TypeInstrument.GUITARE).withPrix(new BigDecimal("999.99")).withQuantiteStock(6))
                .orElseThrow();
        entityManager.clear();

        assertThat(repository.findByMarque("Fender")).containsExactly(first, boundary, updated);
        assertThat(repository.findByType(TypeInstrument.PIANO)).isEmpty();
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1000"))).containsExactly(first);
        assertThat(repository.findByQuantiteStockLessThan(5)).containsExactly(first);

        repository.deleteById(first.getId());
        entityManager.clear();
        assertThat(repository.findByMarque("Fender")).containsExactly(boundary, updated);
        assertThat(repository.findByPrixGreaterThan(new BigDecimal("1000"))).isEmpty();
        assertThat(repository.findByQuantiteStockLessThan(5)).isEmpty();
    }

    @Test
    void anEmptyCatalogReturnsEmptyResultsForEveryCriterion() {
        repository.findAll().forEach(instrument -> repository.deleteById(instrument.getId()));
        entityManager.clear();

        assertThat(repository.findByMarque("Fender")).isEmpty();
        assertThat(repository.findByType(TypeInstrument.GUITARE)).isEmpty();
        assertThat(repository.findByPrixGreaterThan(BigDecimal.ZERO)).isEmpty();
        assertThat(repository.findByQuantiteStockLessThan(5)).isEmpty();
    }

    private Instrument create(String nom, String marque, TypeInstrument type, String prix, int stock) {
        return repository.create(new Instrument(null, nom, marque, type, new BigDecimal(prix), stock, null));
    }
}
