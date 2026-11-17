package fr.formation.musicstore.mapper;

import fr.formation.musicstore.dto.ClientDTO;
import fr.formation.musicstore.entity.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toEntity(ClientDTO dto) {
        return new Client(null, dto.nom(), dto.prenom(), dto.email(), dto.telephone());
    }

    public ClientDTO toDto(Client client) {
        return new ClientDTO(client.getId(), client.getNom(), client.getPrenom(),
                client.getEmail(), client.getTelephone());
    }
}
