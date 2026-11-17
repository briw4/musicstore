package fr.formation.musicstore.repository;

import fr.formation.musicstore.entity.Client;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
class JpaClientRepositoryTests {

    @Autowired
    private ClientRepository repository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void createGeneratesAnIdAndReadsAllFieldsFromTheDatabase() {
        Client input = client().withId(999L);
        Client created = repository.create(input);
        entityManager.clear();

        assertThat(repository).isInstanceOf(JpaClientRepository.class);
        assertThat(created.getId()).isPositive().isNotEqualTo(999L);
        assertThat(input.getId()).isEqualTo(999L);
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(repository.findById(created.getId())).contains(created);
    }

    @Test
    void updatePreservesTheIdAndChangesTheEmailLookupWithoutMutatingTheSnapshot() {
        Client original = repository.create(client());
        Client input = client().withId(999L).withNom("Martin").withEmail("new@example.com").withTelephone(null);

        Client updated = repository.update(original.getId(), input).orElseThrow();
        entityManager.clear();

        assertThat(updated.getId()).isEqualTo(original.getId());
        assertThat(updated).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
        assertThat(repository.findById(original.getId())).contains(updated);
        assertThat(repository.findByEmail(original.getEmail())).isEmpty();
        assertThat(repository.findByEmail("NEW@EXAMPLE.COM")).contains(updated);
        assertThat(original.getNom()).isEqualTo("Dupont");
    }

    @Test
    void missingClientsAreNotCreatedByUpdate() {
        assertThat(repository.findById(Long.MAX_VALUE)).isEmpty();
        assertThat(repository.findByEmail("missing@example.com")).isEmpty();
        assertThat(repository.update(Long.MAX_VALUE, client())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void normalizedEmailAndMaximumLengthFieldsRoundTripThroughTheDatabase() {
        Client input = client().withNom("n".repeat(255)).withPrenom("p".repeat(255))
                .withTelephone("1".repeat(255)).withEmail(" JEAN.DUPONT@EXAMPLE.COM ");
        Client created = repository.create(input);
        Client second = repository.create(client().withEmail("second@example.com"));
        entityManager.clear();

        assertThat(repository.findByEmail(" JEAN.DUPONT@EXAMPLE.COM ")).contains(created);
        assertThat(created.getEmail()).isEqualTo("jean.dupont@example.com");
        assertThat(created).usingRecursiveComparison().ignoringFields("id", "email").isEqualTo(input);
        assertThat(repository.findAll()).containsExactly(created, second);
    }

    private Client client() {
        return new Client(null, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
