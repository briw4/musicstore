package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;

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
    public List<Instrument> findByMarque(String marque) {
        return findAll().stream().filter(instrument -> instrument.getMarque().equalsIgnoreCase(marque.strip())).toList();
    }

    @Override
    public List<Instrument> findByType(TypeInstrument type) {
        return findAll().stream().filter(instrument -> instrument.getType() == type).toList();
    }

    @Override
    public List<Instrument> findByPrixGreaterThan(BigDecimal minimum) {
        return findAll().stream().filter(instrument -> instrument.getPrix().compareTo(minimum) > 0).toList();
    }

    @Override
    public List<Instrument> findByQuantiteStockLessThan(int seuil) {
        return findAll().stream().filter(instrument -> instrument.getQuantiteStock() < seuil).toList();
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
