package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import fr.formation.musicstore.entity.StatutCommande;

public record CommandeDTO(Long id, Long clientId, Instant dateCommande, BigDecimal montant,
        StatutCommande statut, List<ArticleCommandeDTO> articles) {
}
