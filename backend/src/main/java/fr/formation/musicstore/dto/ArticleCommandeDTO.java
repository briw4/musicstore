package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import fr.formation.musicstore.entity.TypeInstrument;

public record ArticleCommandeDTO(Long instrumentId, String nom, String marque, TypeInstrument type,
        BigDecimal prixUnitaire, int quantite, BigDecimal sousTotal) {
}
