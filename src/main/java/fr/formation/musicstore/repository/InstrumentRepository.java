package fr.formation.musicstore.repository;

import java.util.List;
import java.util.Optional;

import fr.formation.musicstore.entity.Instrument;

public interface InstrumentRepository {

    Instrument create(Instrument instrument);

    Optional<Instrument> findById(Long id);

    List<Instrument> findAll();

    Optional<Instrument> update(Long id, Instrument instrument);

    boolean deleteById(Long id);
}
