package fr.formation.musicstore.mapper;

import java.util.Locale;

import fr.formation.musicstore.entity.Client;
import fr.formation.musicstore.entity.ClientJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientPersistenceMapper {

    public ClientJpaEntity toEntity(Client client) {
        var entity = new ClientJpaEntity();
        updateEntity(entity, client);
        return entity;
    }

    public void updateEntity(ClientJpaEntity entity, Client client) {
        entity.setNom(client.getNom());
        entity.setPrenom(client.getPrenom());
        entity.setEmail(normaliserEmail(client.getEmail()));
        entity.setTelephone(client.getTelephone());
    }

    public Client toDomain(ClientJpaEntity entity) {
        return new Client(entity.getId(), entity.getNom(), entity.getPrenom(), entity.getEmail(), entity.getTelephone());
    }

    public String normaliserEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
