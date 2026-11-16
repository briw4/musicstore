package fr.formation.musicstore.service;

import fr.formation.musicstore.dto.ClientDTO;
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

    private ClientDTO client(Long id) {
        return new ClientDTO(id, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
