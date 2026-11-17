package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;

public interface InstrumentRepository {

    Instrument create(Instrument instrument);

    Optional<Instrument> findById(Long id);

    List<Instrument> findAll();

    List<Instrument> findByMarque(String marque);

    List<Instrument> findByType(TypeInstrument type);

    List<Instrument> findByPrixGreaterThan(BigDecimal minimum);

    List<Instrument> findByQuantiteStockLessThan(int seuil);

    Optional<Instrument> update(Long id, Instrument instrument);

    boolean deleteById(Long id);
}
