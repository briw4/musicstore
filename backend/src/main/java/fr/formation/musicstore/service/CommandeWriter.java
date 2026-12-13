package fr.formation.musicstore.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import fr.formation.musicstore.dto.CommandeDTO;
import fr.formation.musicstore.entity.*;
import fr.formation.musicstore.exception.BusinessException;
import fr.formation.musicstore.exception.ResourceNotFoundException;
import fr.formation.musicstore.mapper.CommandeMapper;
import fr.formation.musicstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommandeWriter {
    private final CommandeRepository commandes;
    private final SpringDataClientRepository clients;
    private final SpringDataInstrumentRepository instruments;
    private final CommandeMapper mapper;

    @Transactional
    public CommandeDTO creer(Panier panier) {
        if (panier.getArticles().isEmpty()) {
            throw new BusinessException("Une commande ne peut pas etre vide");
        }
        var commande = new Commande();
        commande.setClient(clients.findById(panier.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable")));
        commande.setDateCommande(Instant.now().truncatedTo(ChronoUnit.MICROS));
        commande.setStatut(StatutCommande.VALIDEE);
        for (var ligne : panier.getArticles()) {
            var instrument = instruments.findById(ligne.instrument().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Instrument introuvable"));
            if (ligne.quantite() <= 0 || ligne.quantite() > instrument.getQuantiteStock()) {
                throw new BusinessException("Stock insuffisant pour l'instrument : " + instrument.getId());
            }
            commande.getArticles().add(new ArticleCommande(instrument.getId(), instrument.getNom(),
                    instrument.getMarque(), instrument.getType(), instrument.getPrix(), ligne.quantite()));
            instrument.setQuantiteStock(instrument.getQuantiteStock() - ligne.quantite());
        }
        return mapper.toDto(commandes.saveAndFlush(commande));
    }
}
