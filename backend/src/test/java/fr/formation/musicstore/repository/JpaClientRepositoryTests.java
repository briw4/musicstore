package fr.formation.musicstore.repository;

import fr.formation.musicstore.entity.Client;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:musicstore-test-${random.uuid};DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@Transactional
class JpaClientRepositoryTests {

    @Autowired
    private ClientRepository repository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private SpringDataClientRepository records;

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

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void databaseRejectsDuplicateEmailsWithoutRelyingOnTheService() {
        Client created = repository.create(client());
        try {
            assertThatThrownBy(() -> repository.create(client().withEmail("JEAN.DUPONT@EXAMPLE.COM")))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(repository.findByEmail(created.getEmail())).contains(created);
            assertThat(repository.findAll()).containsExactly(created);
        } finally {
            records.deleteById(created.getId());
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void duplicateEmailUpdateRollsBackEveryChangedField() {
        Client first = repository.create(client());
        Client second = repository.create(client().withEmail("second@example.com"));
        try {
            assertThatThrownBy(() -> repository.update(second.getId(), client().withNom("Wrong")))
                    .isInstanceOf(DataIntegrityViolationException.class);
            assertThat(repository.findById(first.getId())).contains(first);
            assertThat(repository.findById(second.getId())).contains(second);
        } finally {
            records.deleteById(first.getId());
            records.deleteById(second.getId());
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void staleWritesCannotOverwriteANewerClientVersion() {
        Client created = repository.create(client());
        try {
            var first = records.findById(created.getId()).orElseThrow();
            var stale = records.findById(created.getId()).orElseThrow();
            first.setTelephone("0700000000");
            records.saveAndFlush(first);
            stale.setTelephone("0800000000");

            assertThatThrownBy(() -> records.saveAndFlush(stale))
                    .isInstanceOf(ObjectOptimisticLockingFailureException.class);
            assertThat(repository.findById(created.getId()).orElseThrow().getTelephone()).isEqualTo("0700000000");
        } finally {
            records.deleteById(created.getId());
        }
    }

    private Client client() {
        return new Client(null, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
