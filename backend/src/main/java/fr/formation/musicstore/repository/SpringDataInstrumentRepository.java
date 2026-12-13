package fr.formation.musicstore.repository;

import java.math.BigDecimal;
import java.util.List;

import fr.formation.musicstore.entity.InstrumentJpaEntity;
import fr.formation.musicstore.entity.TypeInstrument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SpringDataInstrumentRepository extends JpaRepository<InstrumentJpaEntity, Long>,
        JpaSpecificationExecutor<InstrumentJpaEntity> {

    List<InstrumentJpaEntity> findByMarqueIgnoreCaseOrderByIdAsc(String marque);

    List<InstrumentJpaEntity> findByTypeOrderByIdAsc(TypeInstrument type);

    List<InstrumentJpaEntity> findByPrixGreaterThanOrderByIdAsc(BigDecimal minimum);

    List<InstrumentJpaEntity> findByQuantiteStockLessThanOrderByIdAsc(int seuil);
}
