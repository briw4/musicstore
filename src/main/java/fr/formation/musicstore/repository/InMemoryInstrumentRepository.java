package fr.formation.musicstore.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import fr.formation.musicstore.entity.Instrument;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryInstrumentRepository implements InstrumentRepository {

    private final Map<Long, Instrument> instruments = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Instrument create(Instrument instrument) {
        Instrument created = instrument.withId(sequence.incrementAndGet());
        instruments.put(created.getId(), created);
        return created;
    }

    @Override
    public Optional<Instrument> findById(Long id) {
        return Optional.ofNullable(instruments.get(id));
    }

    @Override
    public List<Instrument> findAll() {
        return instruments.values().stream()
                .sorted(Comparator.comparing(Instrument::getId))
                .toList();
    }

    @Override
    public Optional<Instrument> update(Long id, Instrument instrument) {
        return Optional.ofNullable(instruments.computeIfPresent(id,
                (key, existing) -> instrument.withId(key)));
    }

    @Override
    public boolean deleteById(Long id) {
        return instruments.remove(id) != null;
    }
}
