package fr.formation.musicstore.repository;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JpaInstrumentRepositoryTests {

    @Autowired
    private InstrumentRepository repository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void createGeneratesAnIdAndReadsEveryFieldFromTheDatabase() {
        Instrument input = instrument().withId(999L);
        Instrument created = repository.create(input);
        entityManager.clear();

        assertThat(repository).isInstanceOf(JpaInstrumentRepository.class);
        assertThat(created.getId()).isPositive().isNotEqualTo(input.getId());
        assertThat(input.getId()).isEqualTo(999L);
        assertThat(repository.findById(created.getId())).contains(created);
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
    }

    @Test
    void updatePreservesTheStoredIdAndDoesNotMutateTheOriginalSnapshot() {
        Instrument original = repository.create(instrument());
        Instrument input = instrument().withId(999L).withPrix(new BigDecimal("249.50")).withQuantiteStock(0);

        Instrument updated = repository.update(original.getId(), input).orElseThrow();
        entityManager.clear();

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(repository.findById(original.getId())).contains(updated);
        assertThat(original.getQuantiteStock()).isEqualTo(3);
        assertThat(original.getPrix()).isEqualByComparingTo("199.90");
    }

    @Test
    void missingRowsAreNotInsertedByUpdateOrDelete() {
        assertThat(repository.findById(Long.MAX_VALUE)).isEmpty();
        assertThat(repository.update(Long.MAX_VALUE, instrument())).isEmpty();
        assertThat(repository.deleteById(Long.MAX_VALUE)).isFalse();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void listIsOrderedAndDeleteActuallyRemovesTheRow() {
        Instrument first = repository.create(instrument());
        Instrument second = repository.create(instrument().withNom("Piano"));
        entityManager.clear();
        assertThat(repository.findAll()).containsExactly(first, second);

        assertThat(repository.deleteById(first.getId())).isTrue();
        entityManager.clear();
        assertThat(repository.findById(first.getId())).isEmpty();
        assertThat(repository.deleteById(first.getId())).isFalse();
        assertThat(repository.findAll()).containsExactly(second);
    }

    @Test
    void databaseKeepsTheMaximumPriceLongDescriptionsAndEnumNames() {
        Instrument input = instrument().withNom("n".repeat(255)).withMarque("m".repeat(255))
                .withPrix(new BigDecimal("9999999999.99")).withQuantiteStock(Integer.MAX_VALUE)
                .withDescription("Description detaillee. ".repeat(300));
        Instrument created = repository.create(input);
        entityManager.clear();

        assertThat(repository.findById(created.getId())).contains(created);
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        String storedType = (String) entityManager.createNativeQuery(
                "select type from instruments where id = :id", String.class)
                .setParameter("id", created.getId()).getSingleResult();
        assertThat(storedType).isEqualTo("GUITARE");
    }

    private Instrument instrument() {
        return new Instrument(null, "Guitare acoustique", "Yamaha", TypeInstrument.GUITARE,
                new BigDecimal("199.90"), 3, "Guitare pour debutant");
    }
}
