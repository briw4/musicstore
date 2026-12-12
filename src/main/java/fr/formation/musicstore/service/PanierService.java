package fr.formation.musicstore.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import fr.formation.musicstore.dto.PanierDTO;
import fr.formation.musicstore.entity.LignePanier;
import fr.formation.musicstore.entity.Panier;
import fr.formation.musicstore.exception.BusinessException;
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

    public PanierDTO ajouterInstrument(Long id, Long instrumentId, int quantite) {
        if (quantite <= 0) {
            throw new BusinessException("La quantite doit etre strictement positive");
        }
        Panier updated = repository.update(id, panier -> {
            var instrument = instruments.findById(instrumentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Instrument introuvable : " + instrumentId));
            var articles = new ArrayList<>(panier.getArticles());
            int index = -1;
            long total = quantite;
            for (int i = 0; i < articles.size(); i++) {
                if (articles.get(i).instrument().getId().equals(instrumentId)) {
                    index = i;
                    total += articles.get(i).quantite();
                    break;
                }
            }
            if (total > instrument.getQuantiteStock()) {
                throw new BusinessException("Stock insuffisant pour l'instrument : " + instrumentId);
            }
            var ligne = new LignePanier(instrument, (int) total);
            if (index < 0) {
                articles.add(ligne);
            } else {
                articles.set(index, ligne);
            }
            return panier.withArticles(articles);
        }).orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + id));
        return mapper.toDto(updated);
    }

    public PanierDTO retirerInstrument(Long id, Long instrumentId) {
        Panier updated = repository.update(id, panier -> {
            var articles = new ArrayList<>(panier.getArticles());
            if (!articles.removeIf(ligne -> ligne.instrument().getId().equals(instrumentId))) {
                throw new ResourceNotFoundException("Instrument absent du panier : " + instrumentId);
            }
            return panier.withArticles(articles);
        }).orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + id));
        return mapper.toDto(updated);
    }

    private Panier trouver(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + id));
    }

    public PanierDTO modifierQuantite(Long id, Long instrumentId, int quantite) {
        if (quantite <= 0) throw new BusinessException("La quantite doit etre strictement positive");
        Panier updated = repository.update(id, panier -> {
            var articles = new ArrayList<>(panier.getArticles());
            int index = -1;
            for (int i = 0; i < articles.size(); i++) {
                if (articles.get(i).instrument().getId().equals(instrumentId)) { index = i; break; }
            }
            if (index < 0) throw new ResourceNotFoundException("Instrument absent du panier : " + instrumentId);
            var instrument = instruments.findById(instrumentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Instrument introuvable : " + instrumentId));
            if (quantite > instrument.getQuantiteStock()) {
                throw new BusinessException("Stock insuffisant pour l'instrument : " + instrumentId);
            }
            articles.set(index, new LignePanier(instrument, quantite));
            return panier.withArticles(articles);
        }).orElseThrow(() -> new ResourceNotFoundException("Panier introuvable : " + id));
        return mapper.toDto(updated);
    }
}
