package fr.formation.musicstore.dto;

import java.util.List;

public record PageCatalogueDTO(List<InstrumentDTO> contenu, int page, int taille, long totalElements, int totalPages) {
}
