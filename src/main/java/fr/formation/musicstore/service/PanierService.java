package fr.formation.musicstore.service;

import java.math.BigDecimal;
import java.util.List;

import fr.formation.musicstore.dto.PanierDTO;
import fr.formation.musicstore.entity.Panier;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.PanierMapper;
import fr.formation.musicstore.repository.ClientRepository;
import fr.formation.musicstore.repository.InstrumentRepository;
import fr.formation.musicstore.repository.PanierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PanierService {

    private final PanierRepository repository;
    private final ClientRepository clients;
    private final InstrumentRepository instruments;
    private final PanierMapper mapper;

    public PanierDTO creer(Long clientId) {
        if (clients.findById(clientId).isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + clientId);
        }
        return mapper.toDto(repository.create(new Panier(null, clientId, List.of())));
    }

    public PanierDTO consulter(Long id) {
        return mapper.toDto(trouver(id));
    }

    public BigDecimal calculerTotal(Long id) {
        return trouver(id).getMontantTotal();
    }

    private Panier trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + id));
    }
}
