package fr.formation.musicstore.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import fr.formation.musicstore.entity.Client;

public class InMemoryClientRepository implements ClientRepository {

    private final Map<Long, Client> clients = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Client create(Client client) {
        Client created = client.withId(sequence.incrementAndGet());
        clients.put(created.getId(), created);
        return created;
    }

    @Override
    public Optional<Client> findById(Long id) {
        return Optional.ofNullable(clients.get(id));
    }

    @Override
    public Optional<Client> findByEmail(String email) {
        return clients.values().stream()
                .filter(client -> client.getEmail().equalsIgnoreCase(email.strip())).findFirst();
    }

    @Override
    public List<Client> findAll() {
        return clients.values().stream()
                .sorted(Comparator.comparing(Client::getId))
                .toList();
    }

    @Override
    public Optional<Client> update(Long id, Client client) {
        return Optional.ofNullable(clients.computeIfPresent(id,
                (key, existing) -> client.withId(key)));
    }
}
