package fr.formation.musicstore.repository;

import fr.formation.musicstore.entity.Client;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryClientRepositoryTests {

    private final ClientRepository repository = new InMemoryClientRepository();

    @Test
    void createGeneratesUniqueIdsWithoutMutatingInput() {
        Client input = client().withId(50L);

        Client first = repository.create(input);
        Client second = repository.create(input);

        assertThat(first.getId()).isPositive().isNotEqualTo(second.getId());
        assertThat(input.getId()).isEqualTo(50L);
        assertThat(repository.findAll()).containsExactly(first, second);
    }

    @Test
    void updateKeepsTheStoredId() {
        Client original = repository.create(client());

        Client updated = repository.update(original.getId(),
                client().withId(99L).withTelephone("0700000000")).orElseThrow();

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated.getTelephone()).isEqualTo("0700000000");
        assertThat(repository.findById(original.getId())).contains(updated);
        assertThat(original.getTelephone()).isEqualTo("0601020304");
    }

    @Test
    void updateDoesNotCreateAMissingClient() {
        assertThat(repository.update(99L, client())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    private Client client() {
        return new Client(null, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
