package fr.formation.musicstore.mapper;

import fr.formation.musicstore.entity.Instrument;
import fr.formation.musicstore.entity.InstrumentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class InstrumentPersistenceMapper {

    public InstrumentJpaEntity toEntity(Instrument instrument) {
        var entity = new InstrumentJpaEntity();
        updateEntity(entity, instrument);
        return entity;
    }

    public void updateEntity(InstrumentJpaEntity entity, Instrument instrument) {
        entity.setNom(instrument.getNom());
        entity.setMarque(instrument.getMarque());
        entity.setType(instrument.getType());
        entity.setPrix(instrument.getPrix());
        entity.setQuantiteStock(instrument.getQuantiteStock());
        entity.setDescription(instrument.getDescription());
    }

    public Instrument toDomain(InstrumentJpaEntity entity) {
        return new Instrument(entity.getId(), entity.getNom(), entity.getMarque(), entity.getType(),
                entity.getPrix(), entity.getQuantiteStock(), entity.getDescription());
    }
}
