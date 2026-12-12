package fr.formation.musicstore.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AjouterInstrumentPanierDTO(
        @NotNull(message = "L'instrument est obligatoire")
        @Positive(message = "L'identifiant de l'instrument doit etre positif") Long instrumentId,
        @NotNull(message = "La quantite est obligatoire")
        @Positive(message = "La quantite doit etre strictement positive") Integer quantite) {
}
