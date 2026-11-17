package fr.formation.musicstore.dto;

import java.math.BigDecimal;
import java.util.List;

public record PanierDTO(Long id, Long clientId, List<LignePanierDTO> articles, BigDecimal montantTotal) {
}
