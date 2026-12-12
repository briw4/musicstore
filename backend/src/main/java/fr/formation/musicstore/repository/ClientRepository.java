package fr.formation.musicstore.repository;

import java.util.List;
import java.util.Optional;

import fr.formation.musicstore.entity.Client;

public interface ClientRepository {

    Client create(Client client);

    Optional<Client> findById(Long id);

    Optional<Client> findByEmail(String email);

    List<Client> findAll();

    Optional<Client> update(Long id, Client client);
}
