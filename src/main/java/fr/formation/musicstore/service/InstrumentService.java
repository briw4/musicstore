package fr.formation.musicstore.service;

import java.math.BigDecimal;
import java.util.List;

import fr.formation.musicstore.dto.InstrumentDTO;
import fr.formation.musicstore.entity.TypeInstrument;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.InstrumentMapper;
import fr.formation.musicstore.repository.InstrumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InstrumentService {

    private final InstrumentRepository repository;
    private final InstrumentMapper mapper;

    public InstrumentDTO ajouter(InstrumentDTO dto) {
        return mapper.toDto(repository.create(mapper.toEntity(dto)));
    }

    public InstrumentDTO modifier(Long id, InstrumentDTO dto) {
        return repository.update(id, mapper.toEntity(dto))
                .map(mapper::toDto)
                .orElseThrow(() -> notFound(id));
    }

    public void supprimer(Long id) {
        if (!repository.deleteById(id)) {
            throw notFound(id);
        }
    }

    public InstrumentDTO consulter(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> notFound(id));
    }

    public List<InstrumentDTO> consulterTous() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public List<InstrumentDTO> rechercherParMarque(String marque) {
        return repository.findByMarque(marque).stream().map(mapper::toDto).toList();
    }

    public List<InstrumentDTO> rechercherParType(TypeInstrument type) {
        return repository.findByType(type).stream().map(mapper::toDto).toList();
    }

    public List<InstrumentDTO> rechercherPrixSuperieur(BigDecimal minimum) {
        return repository.findByPrixGreaterThan(minimum).stream().map(mapper::toDto).toList();
    }

    public List<InstrumentDTO> rechercherStockFaible(int seuil) {
        return repository.findByQuantiteStockLessThan(seuil).stream().map(mapper::toDto).toList();
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Instrument introuvable : " + id);
    }
}
