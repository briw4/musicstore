package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.LignePanier;
import fr.formation.musicstore.entity.Panier;
import fr.formation.musicstore.entity.TypeInstrument;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryPanierRepositoryTests {

    private final PanierRepository repository = new InMemoryPanierRepository();

    @Test
    void creationGeneratesUniqueIdsWithoutChangingTheInput() {
        Panier input = new Panier(99L, 1L, List.of());
        Panier first = repository.create(input);
        Panier second = repository.create(input);

        assertThat(first.getId()).isPositive().isNotEqualTo(second.getId()).isNotEqualTo(99L);
        assertThat(repository.findById(first.getId())).contains(first);
        assertThat(first.getClientId()).isEqualTo(1L);
        assertThat(input.getId()).isEqualTo(99L);
        assertThat(first.getMontantTotal()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void missingCartDoesNotRunAnUpdateOrCreateACart() {
        assertThat(repository.findById(99L)).isEmpty();
        assertThat(repository.update(99L, panier -> {
            throw new AssertionError("A missing cart must not be updated");
        })).isEmpty();
        assertThat(repository.findById(99L)).isEmpty();
    }

    @Test
    void articleListsAreImmutableSnapshotsAndTotalsUseDecimalArithmetic() {
        Instrument instrument = new Instrument(1L, "Mediator", "Dunlop", TypeInstrument.ACCESSOIRE,
                new BigDecimal("0.10"), 10, null);
        var articles = new ArrayList<>(List.of(new LignePanier(instrument, 3)));
        Panier original = repository.create(new Panier(null, 1L, articles));
        articles.clear();

        Panier updated = repository.update(original.getId(), panier -> panier.withArticles(List.of()))
                .orElseThrow();

        assertThat(original.getArticles()).hasSize(1);
        assertThat(original.getMontantTotal()).isEqualByComparingTo("0.30");
        assertThat(updated.getArticles()).isEmpty();
        assertThat(repository.findById(original.getId())).contains(updated);
        assertThatThrownBy(() -> original.getArticles().clear()).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void failedUpdatePreservesTheStoredCart() {
        Panier original = repository.create(new Panier(null, 1L, List.of()));

        assertThatThrownBy(() -> repository.update(original.getId(), panier -> {
            throw new IllegalStateException("Rejected update");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(repository.findById(original.getId())).contains(original);
    }
}
