package fr.formation.musicstore.mapper;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.entity.Instrument;
import org.springframework.stereotype.Component;

@Component
public class InstrumentMapper {

    public Instrument toEntity(InstrumentDTO dto) {
        return new Instrument(null, dto.nom(), dto.marque(), dto.type(), dto.prix(),
                dto.quantiteStock(), dto.description());
    }

    public InstrumentDTO toDto(Instrument instrument) {
        return new InstrumentDTO(instrument.getId(), instrument.getNom(), instrument.getMarque(),
                instrument.getType(), instrument.getPrix(), instrument.getQuantiteStock(),
                instrument.getDescription());
    }
}
