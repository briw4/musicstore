package fr.formation.musicstore.repository;

import fr.formation.musicstore.entity.InstrumentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataInstrumentRepository extends JpaRepository<InstrumentJpaEntity, Long> {
}
