package fr.formation.musicstore.dto;

import java.math.BigDecimal;

public record LignePanierDTO(InstrumentDTO instrument, int quantite, BigDecimal sousTotal) {
}
