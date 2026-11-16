package fr.formation.musicstore.service;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.mapper.ClientMapper;
import fr.formation.musicstore.repository.InMemoryClientRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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

    private ClientDTO client(Long id) {
        return new ClientDTO(id, "Dupont", "Jean", "jean.dupont@example.com", "0601020304");
    }
}
