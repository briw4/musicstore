package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import java.util.Map;

public record StatistiquesCatalogueDTO(long nombreInstruments, long quantiteTotale, BigDecimal valeurStock,
        BigDecimal prixMoyen, InstrumentDTO produitLePlusCher, Map<String, Long> repartitionParMarque,
        long ruptures, long stockFaible, Map<String, BigDecimal> valeurParMarque) {
}
