package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.mapper.InstrumentPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JpaInstrumentRepository implements InstrumentRepository {

    private final SpringDataInstrumentRepository records;
    private final InstrumentPersistenceMapper mapper;

    @Override
    @Transactional
    public Instrument create(Instrument instrument) {
        return mapper.toDomain(records.saveAndFlush(mapper.toEntity(instrument)));
    }

    @Override
    public Optional<Instrument> findById(Long id) {
        return records.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Instrument> findAll() {
        return records.findAll(Sort.by("id")).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Instrument> findByMarque(String marque) {
        return records.findByMarqueIgnoreCaseOrderByIdAsc(marque.strip()).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Instrument> findByType(TypeInstrument type) {
        return records.findByTypeOrderByIdAsc(type).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Instrument> findByPrixGreaterThan(BigDecimal minimum) {
        return records.findByPrixGreaterThanOrderByIdAsc(minimum).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Instrument> findByQuantiteStockLessThan(int seuil) {
        return records.findByQuantiteStockLessThanOrderByIdAsc(seuil).stream().map(mapper::toDomain).toList();
    }

    @Override
    @Transactional
    public Optional<Instrument> update(Long id, Instrument instrument) {
        return records.findById(id).map(entity -> {
            mapper.updateEntity(entity, instrument);
            records.flush();
            return mapper.toDomain(entity);
        });
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        return records.findById(id).map(entity -> {
            records.delete(entity);
            records.flush();
            return true;
        }).orElse(false);
    }
}
