package fr.formation.musicstore.repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.UnaryOperator;

import fr.formation.musicstore.entity.Panier;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryPanierRepository implements PanierRepository {

    private final Map<Long, Panier> paniers = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Panier create(Panier panier) {
        Panier created = panier.withId(sequence.incrementAndGet());
        paniers.put(created.getId(), created);
        return created;
    }

    @Override
    public Optional<Panier> findById(Long id) {
        return Optional.ofNullable(paniers.get(id));
    }

    @Override
    public Optional<Panier> update(Long id, UnaryOperator<Panier> operation) {
        return Optional.ofNullable(paniers.computeIfPresent(id, (key, panier) -> operation.apply(panier)));
    }
}
