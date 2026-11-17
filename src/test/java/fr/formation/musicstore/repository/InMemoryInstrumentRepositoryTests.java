package fr.formation.musicstore.repository;

import java.math.BigDecimal;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryInstrumentRepositoryTests {

    private final InstrumentRepository repository = new InMemoryInstrumentRepository();

    @Test
    void createGeneratesUniqueIdsWithoutMutatingInput() {
        Instrument input = instrument().withId(50L);

        Instrument first = repository.create(input);
        Instrument second = repository.create(input);

        assertThat(first.getId()).isPositive().isNotEqualTo(second.getId());
        assertThat(input.getId()).isEqualTo(50L);
        assertThat(repository.findAll()).containsExactly(first, second);
    }

    @Test
    void updateKeepsTheStoredId() {
        Instrument original = repository.create(instrument());

        Instrument updated = repository.update(original.getId(),
                instrument().withId(99L).withQuantiteStock(7)).orElseThrow();

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated.getQuantiteStock()).isEqualTo(7);
        assertThat(repository.findById(original.getId())).contains(updated);
        assertThat(original.getQuantiteStock()).isEqualTo(3);
    }

    @Test
    void updateDoesNotCreateAMissingInstrument() {
        assertThat(repository.update(99L, instrument())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void deleteRemovesTheInstrumentWithoutReusingItsId() {
        Instrument original = repository.create(instrument());

        assertThat(repository.deleteById(original.getId())).isTrue();
        assertThat(repository.deleteById(original.getId())).isFalse();
        assertThat(repository.findById(original.getId())).isEmpty();
        assertThat(repository.create(instrument()).getId()).isGreaterThan(original.getId());
    }

    private Instrument instrument() {
        return new Instrument(null, "Guitare acoustique", "Yamaha", TypeInstrument.GUITARE,
                new BigDecimal("199.90"), 3, "Guitare pour debutant");
    }
}
