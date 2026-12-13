package fr.formation.musicstore.service;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.exception.BusinessException;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.ClientMapper;
import fr.formation.musicstore.repository.InMemoryClientRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientServiceTests {

    private final ClientService service = new ClientService(
            new InMemoryClientRepository(), new ClientMapper());

    @Test
    void creerGeneratesAnIdAndPreservesAllFields() {
        ClientDTO input = client(99L);

        ClientDTO created = service.creer(input);

        assertThat(created.id()).isPositive().isNotEqualTo(input.id());
        assertThat(created).usingRecursiveComparison().ignoringFields("id").isEqualTo(input);
    }

    @Test
    void consulterReturnsTheClient() {
        ClientDTO created = service.creer(client(null));

        assertThat(service.consulter(created.id())).isEqualTo(created);
    }

    @Test
    void consulterAnUnknownClientFails() {
        assertThatThrownBy(() -> service.consulter(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void consulterParEmailIgnoresCaseAndRejectsAnUnknownEmail() {
        var created = service.creer(client(null));

        assertThat(service.consulterParEmail("JEAN.DUPONT@EXAMPLE.COM")).isEqualTo(created);
        assertThatThrownBy(() -> service.consulterParEmail("missing@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void duplicateEmailsCannotCreateOrOverwriteAnotherClient() {
        var first = service.creer(client(null));
        var second = service.creer(new ClientDTO(null, "Martin", "Alice", "alice@example.com", null));

        assertThatThrownBy(() -> service.creer(client(null))).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> service.modifier(second.id(), client(null)))
                .isInstanceOf(BusinessException.class);
        assertThat(service.consulter(second.id())).isEqualTo(second);
        assertThat(service.modifier(first.id(), client(null))).isEqualTo(first);
        assertThat(service.consulterTous()).containsExactly(first, second);
    }

    @Test
    void updatingAMissingClientReturnsNotFoundEvenIfTheEmailIsTaken() {
        service.creer(client(null));

        assertThatThrownBy(() -> service.modifier(Long.MAX_VALUE, client(null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private ClientDTO client(Long id) {
        return new ClientDTO(id, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
